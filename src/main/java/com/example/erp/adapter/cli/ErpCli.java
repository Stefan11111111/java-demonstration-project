package com.example.erp.adapter.cli;

import com.example.erp.adapter.json.JacksonFileErpStateStore;
import com.example.erp.application.CustomerCatalog;
import com.example.erp.application.ErpService;
import com.example.erp.application.ErpStateStore;
import com.example.erp.application.Inventory;
import com.example.erp.application.OrderBook;
import com.example.erp.application.PersistenceException;
import com.example.erp.application.ProductCatalog;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import com.example.erp.domain.SalesOrder;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** Public command-line boundary with deterministic exit codes and injectable output for tests. */
public final class ErpCli {
  public static final int SUCCESS = 0;
  public static final int USAGE_ERROR = 2;
  public static final int DOMAIN_ERROR = 3;
  public static final int PERSISTENCE_ERROR = 4;

  private final PrintWriter output;
  private final PrintWriter errors;

  public ErpCli(PrintWriter output, PrintWriter errors) {
    this.output = Objects.requireNonNull(output, "output");
    this.errors = Objects.requireNonNull(errors, "errors");
  }

  public int run(String... arguments) {
    try {
      return execute(arguments);
    } catch (CliUsageException failure) {
      errors.println("Input error: " + failure.getMessage());
      errors.println(usage());
      return USAGE_ERROR;
    } catch (PersistenceException failure) {
      errors.println("Persistence error: " + failure.getMessage());
      return PERSISTENCE_ERROR;
    } catch (IllegalArgumentException | IllegalStateException failure) {
      errors.println("ERP error: " + failure.getMessage());
      return DOMAIN_ERROR;
    }
  }

  private int execute(String[] arguments) {
    if (arguments == null || arguments.length == 0) {
      throw new CliUsageException("a command is required");
    }
    return switch (arguments[0]) {
      case "demo" -> runDemo(arguments);
      case "show" -> show(arguments);
      case "stock" -> showStock(arguments);
      case "help", "--help", "-h" -> printHelp(arguments);
      default -> throw new CliUsageException("unknown command: " + arguments[0]);
    };
  }

  private int runDemo(String[] arguments) {
    requireCount(arguments, 2, "demo <state-file>");
    Path file = Path.of(arguments[1]);
    ErpStateStore store = new JacksonFileErpStateStore(file);
    ErpService erp = emptyService();

    var productId = new ProductId("P-100");
    var customerId = new CustomerId("C-100");
    var orderId = new OrderId("O-100");
    erp.createProduct(productId, new Name("Learning Keyboard"));
    erp.createCustomer(customerId, new Name("Ada Learner"));
    erp.receiveStock(productId, new Quantity(10));
    output.println("Received stock: product=P-100 available=10");
    erp.createOrder(orderId, customerId, List.of(new OrderLine(productId, new Quantity(3))));
    renderOrder(erp.findOrder(orderId));
    erp.allocateOrder(orderId);
    output.println("Allocated order: O-100; available stock=7");
    erp.fulfillOrder(orderId);
    renderOrder(erp.findOrder(orderId));
    store.save(erp.snapshot());
    output.println("Saved state: " + file.toAbsolutePath());

    ErpService restored = ErpService.restore(store.load());
    output.println("Loaded state successfully");
    renderOrder(restored.findOrder(orderId));
    output.println("Available stock: product=P-100 quantity=" + restored.availableStock(productId));
    return SUCCESS;
  }

  private int show(String[] arguments) {
    requireCount(arguments, 2, "show <state-file>");
    ErpService erp = load(arguments[1]);
    var state = erp.snapshot();
    output.printf(
        "State: products=%d customers=%d orders=%d%n",
        state.products().size(), state.customers().size(), state.orders().size());
    state.orders().forEach(order -> renderOrder(erp.findOrder(order.id())));
    state
        .stock()
        .forEach(
            stock ->
                output.printf(
                    "Available stock: product=%s quantity=%d%n",
                    stock.productId().value(), stock.quantity()));
    return SUCCESS;
  }

  private int showStock(String[] arguments) {
    requireCount(arguments, 3, "stock <state-file> <product-id>");
    ErpService erp = load(arguments[1]);
    ProductId productId = new ProductId(arguments[2]);
    output.printf(
        "Available stock: product=%s quantity=%d%n",
        productId.value(), erp.availableStock(productId));
    return SUCCESS;
  }

  private int printHelp(String[] arguments) {
    requireCount(arguments, 1, "help");
    output.println(usage());
    return SUCCESS;
  }

  private ErpService load(String file) {
    return ErpService.restore(new JacksonFileErpStateStore(Path.of(file)).load());
  }

  private void renderOrder(SalesOrder order) {
    output.printf(
        "Order: id=%s customer=%s state=%s lines=%d%n",
        order.id().value(), order.customerId().value(), order.state(), order.lines().size());
  }

  private static ErpService emptyService() {
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    return new ErpService(
        products, customers, new Inventory(products), new OrderBook(products, customers));
  }

  private static void requireCount(String[] arguments, int expected, String syntax) {
    if (arguments.length != expected) {
      throw new CliUsageException("expected: " + syntax);
    }
  }

  private static String usage() {
    return "Usage: erp demo <state-file> | show <state-file> | stock <state-file> <product-id> | help";
  }

  private static final class CliUsageException extends RuntimeException {
    CliUsageException(String message) {
      super(message);
    }
  }
}
