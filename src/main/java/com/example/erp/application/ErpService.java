package com.example.erp.application;

import com.example.erp.domain.Customer;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.Product;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import com.example.erp.domain.SalesOrder;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Narrow application facade for the framework-independent ERP workflow. */
public final class ErpService {
  private final ProductCatalog products;
  private final CustomerCatalog customers;
  private final Inventory inventory;
  private final OrderBook orders;
  private final FulfillmentCheck fulfillmentCheck;

  public ErpService(
      ProductCatalog products, CustomerCatalog customers, Inventory inventory, OrderBook orders) {
    this(products, customers, inventory, orders, FulfillmentCheck.NONE);
  }

  public ErpService(
      ProductCatalog products,
      CustomerCatalog customers,
      Inventory inventory,
      OrderBook orders,
      FulfillmentCheck fulfillmentCheck) {
    this.products = Objects.requireNonNull(products, "products");
    this.customers = Objects.requireNonNull(customers, "customers");
    this.inventory = Objects.requireNonNull(inventory, "inventory");
    this.orders = Objects.requireNonNull(orders, "orders");
    this.fulfillmentCheck = Objects.requireNonNull(fulfillmentCheck, "fulfillmentCheck");
  }

  public Product createProduct(ProductId id, Name name) {
    return products.create(id, name);
  }

  public Customer createCustomer(CustomerId id, Name name) {
    return customers.create(id, name);
  }

  public void receiveStock(ProductId id, Quantity quantity) {
    inventory.receive(id, quantity);
  }

  public int availableStock(ProductId id) {
    return inventory.available(id);
  }

  public SalesOrder createOrder(OrderId id, CustomerId customerId, List<OrderLine> lines) {
    return orders.create(id, customerId, lines);
  }

  public SalesOrder findOrder(OrderId id) {
    return orders.require(id);
  }

  public void allocateOrder(OrderId id) {
    SalesOrder order = orders.require(id);
    if (order.state() != com.example.erp.domain.OrderState.NEW) {
      order.allocate();
    }
    inventory.allocate(order.lines());
    order.allocate();
  }

  public void fulfillOrder(OrderId id) {
    SalesOrder order = orders.require(id);
    fulfillmentCheck.verify(order);
    order.fulfill();
  }

  public ErpState snapshot() {
    var productSnapshots =
        products.all().stream()
            .map(product -> new ErpState.ProductSnapshot(product.id(), product.name()))
            .toList();
    var customerSnapshots =
        customers.all().stream()
            .map(customer -> new ErpState.CustomerSnapshot(customer.id(), customer.name()))
            .toList();
    var stockSnapshots =
        inventory.stockLevels().entrySet().stream()
            .filter(entry -> entry.getValue() > 0)
            .sorted(Comparator.comparing(entry -> entry.getKey().value()))
            .map(entry -> new ErpState.StockSnapshot(entry.getKey(), entry.getValue()))
            .toList();
    var orderSnapshots =
        orders.all().stream()
            .map(
                order ->
                    new ErpState.OrderSnapshot(
                        order.id(),
                        order.customerId(),
                        order.lines().stream()
                            .map(
                                line ->
                                    new ErpState.LineSnapshot(line.productId(), line.quantity()))
                            .toList(),
                        order.state()))
            .toList();
    return new ErpState(productSnapshots, customerSnapshots, stockSnapshots, orderSnapshots);
  }

  /** Builds a fresh core before returning it, so a failed restore cannot mutate an active core. */
  public static ErpService restore(ErpState state) {
    Objects.requireNonNull(state, "state");
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var inventory = new Inventory(products);
    var orders = new OrderBook(products, customers);
    var restored = new ErpService(products, customers, inventory, orders);

    state.products().forEach(product -> restored.createProduct(product.id(), product.name()));
    state.customers().forEach(customer -> restored.createCustomer(customer.id(), customer.name()));
    state.stock().stream()
        .filter(item -> item.quantity() > 0)
        .forEach(item -> restored.receiveStock(item.productId(), new Quantity(item.quantity())));
    state.orders().forEach(order -> restoreOrder(restored, order));
    return restored;
  }

  private static void restoreOrder(ErpService restored, ErpState.OrderSnapshot snapshot) {
    SalesOrder order =
        restored.createOrder(
            snapshot.id(),
            snapshot.customerId(),
            snapshot.lines().stream()
                .map(line -> new OrderLine(line.productId(), line.quantity()))
                .toList());
    if (snapshot.state() == com.example.erp.domain.OrderState.ALLOCATED
        || snapshot.state() == com.example.erp.domain.OrderState.FULFILLED) {
      order.allocate();
    }
    if (snapshot.state() == com.example.erp.domain.OrderState.FULFILLED) {
      order.fulfill();
    }
  }
}
