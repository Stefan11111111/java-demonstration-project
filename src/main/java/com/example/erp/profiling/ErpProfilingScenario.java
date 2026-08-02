package com.example.erp.profiling;

import com.example.erp.adapter.json.JacksonFileErpStateStore;
import com.example.erp.adapter.local.DelayingFulfillmentCheck;
import com.example.erp.application.CustomerCatalog;
import com.example.erp.application.ErpService;
import com.example.erp.application.ErpState;
import com.example.erp.application.Inventory;
import com.example.erp.application.OrderBook;
import com.example.erp.application.ProductCatalog;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.OrderState;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

/** Composes real ERP paths for a repeatable CPU, blocking, allocation, and GC workload. */
public final class ErpProfilingScenario {
  public ProfilingSummary run(ProfilingConfiguration configuration, Path stateFile) {
    Objects.requireNonNull(configuration, "configuration");
    Objects.requireNonNull(stateFile, "stateFile");
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var inventory = new Inventory(products);
    var orders = new OrderBook(products, customers);
    var check = new DelayingFulfillmentCheck(configuration.delay());
    var erp = new ErpService(products, customers, inventory, orders, check);

    createMasterData(erp, configuration);
    processOrders(erp, configuration);

    ErpState state = erp.snapshot();
    var store = new JacksonFileErpStateStore(stateFile);
    store.save(state);
    ErpState restored = store.load();
    if (!state.equals(restored)) {
      throw new IllegalStateException("saved and restored profiling state differ");
    }
    return summarize(restored, check.completedChecks());
  }

  private static void createMasterData(ErpService erp, ProfilingConfiguration configuration) {
    int stockPerProduct =
        Math.addExact(
            Math.multiplyExact(
                Math.floorDiv(configuration.orderCount(), configuration.productCount()) + 1,
                configuration.orderQuantity()),
            10);
    for (int product = 0; product < configuration.productCount(); product++) {
      ProductId id = productId(product);
      erp.createProduct(id, new Name("Profiling product " + product));
      erp.receiveStock(id, new Quantity(stockPerProduct));
    }
    for (int customer = 0; customer < configuration.customerCount(); customer++) {
      erp.createCustomer(customerId(customer), new Name("Profiling customer " + customer));
    }
  }

  private static void processOrders(ErpService erp, ProfilingConfiguration configuration) {
    for (int order = 0; order < configuration.orderCount(); order++) {
      OrderId orderId = new OrderId("O-" + order);
      erp.createOrder(
          orderId,
          customerId(order % configuration.customerCount()),
          List.of(
              new OrderLine(
                  productId(order % configuration.productCount()),
                  new Quantity(configuration.orderQuantity()))));
      erp.allocateOrder(orderId);
      erp.fulfillOrder(orderId);
    }
  }

  private static ProfilingSummary summarize(ErpState state, int externalChecks) {
    int fulfilled =
        Math.toIntExact(
            state.orders().stream().filter(order -> order.state() == OrderState.FULFILLED).count());
    long remainingStock = state.stock().stream().mapToLong(ErpState.StockSnapshot::quantity).sum();
    String canonical =
        state.products()
            + "|"
            + state.customers()
            + "|"
            + state.stock()
            + "|"
            + state.orders()
            + "|checks="
            + externalChecks;
    return new ProfilingSummary(
        state.products().size(),
        state.customers().size(),
        state.orders().size(),
        fulfilled,
        remainingStock,
        externalChecks,
        sha256(canonical));
  }

  private static String sha256(String value) {
    try {
      byte[] digest =
          MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException impossible) {
      throw new IllegalStateException("Java runtime does not provide SHA-256", impossible);
    }
  }

  private static ProductId productId(int index) {
    return new ProductId("P-" + index);
  }

  private static CustomerId customerId(int index) {
    return new CustomerId("C-" + index);
  }
}
