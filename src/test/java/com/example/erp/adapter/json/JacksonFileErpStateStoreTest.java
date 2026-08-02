package com.example.erp.adapter.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.erp.application.CustomerCatalog;
import com.example.erp.application.ErpService;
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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JacksonFileErpStateStoreTest {
  @TempDir Path temporaryDirectory;

  @Test
  void savesReadableJsonAndLoadsACompleteFulfilledState() throws IOException {
    var original = populatedService();
    Path file = temporaryDirectory.resolve("erp-state.json");
    var store = new JacksonFileErpStateStore(file);

    store.save(original.snapshot());
    ErpService restored = ErpService.restore(store.load());

    assertEquals(original.snapshot(), restored.snapshot());
    String json = Files.readString(file);
    assertTrue(json.contains("\n  \"products\""));
    assertTrue(json.contains("\"FULFILLED\""));
    assertTrue(json.contains("\"Inspectable Widget\""));
  }

  @Test
  void malformedJsonProducesActionableFailureWithCause() throws IOException {
    Path file = temporaryDirectory.resolve("malformed.json");
    Files.writeString(file, "{ definitely not JSON }");

    PersistenceException failure =
        assertThrows(PersistenceException.class, () -> new JacksonFileErpStateStore(file).load());

    assertTrue(failure.getMessage().contains(file.toAbsolutePath().toString()));
    assertNotNull(failure.getCause());
  }

  @Test
  void missingAndUnreadableLocationsProduceDistinctActionableLoadFailures() throws IOException {
    Path missing = temporaryDirectory.resolve("missing.json");
    Path directory = Files.createDirectory(temporaryDirectory.resolve("not-a-file"));

    PersistenceException missingFailure =
        assertThrows(
            PersistenceException.class, () -> new JacksonFileErpStateStore(missing).load());
    PersistenceException readFailure =
        assertThrows(
            PersistenceException.class, () -> new JacksonFileErpStateStore(directory).load());

    assertTrue(missingFailure.getMessage().contains("could not load"));
    assertNotNull(missingFailure.getCause());
    assertTrue(readFailure.getMessage().contains(directory.toAbsolutePath().toString()));
    assertNotNull(readFailure.getCause());
  }

  @Test
  void failedWriteReportsCauseAndDoesNotCreateTheTarget() {
    Path file = temporaryDirectory.resolve("missing-parent").resolve("state.json");

    PersistenceException failure =
        assertThrows(
            PersistenceException.class,
            () -> new JacksonFileErpStateStore(file).save(populatedService().snapshot()));

    assertTrue(failure.getMessage().contains(file.toAbsolutePath().toString()));
    assertNotNull(failure.getCause());
    assertTrue(Files.notExists(file));
  }

  private static ErpService populatedService() {
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var inventory = new Inventory(products);
    var orders = new OrderBook(products, customers);
    var erp = new ErpService(products, customers, inventory, orders);
    var firstProduct = new ProductId("P-1");
    var secondProduct = new ProductId("P-2");
    var customer = new CustomerId("C-1");
    var order = new OrderId("O-1");
    erp.createProduct(firstProduct, new Name("Inspectable Widget"));
    erp.createProduct(secondProduct, new Name("Gadget"));
    erp.createCustomer(customer, new Name("Ada Lovelace"));
    erp.receiveStock(firstProduct, new Quantity(10));
    erp.receiveStock(secondProduct, new Quantity(7));
    erp.createOrder(
        order,
        customer,
        List.of(
            new OrderLine(firstProduct, new Quantity(4)),
            new OrderLine(secondProduct, new Quantity(2))));
    erp.allocateOrder(order);
    erp.fulfillOrder(order);
    return erp;
  }
}
