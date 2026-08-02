package com.example.erp.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ErpStateTest {
  @Test
  void snapshotAndRestorePreserveStateAcrossDefensiveCollectionBoundaries() {
    var erp = populatedService();
    ErpState snapshot = erp.snapshot();

    assertThrows(UnsupportedOperationException.class, () -> snapshot.products().clear());
    assertThrows(
        UnsupportedOperationException.class, () -> snapshot.orders().getFirst().lines().clear());
    assertEquals(snapshot, ErpService.restore(snapshot).snapshot());
  }

  @Test
  void stateCopiesCallerOwnedLists() {
    var products =
        new ArrayList<>(
            List.of(
                new ErpState.ProductSnapshot(
                    new ProductId("P-1"), new Name("Inspectable Widget"))));
    var state = new ErpState(products, List.of(), List.of(), List.of());

    products.clear();

    assertEquals(1, state.products().size());
  }

  @Test
  void failedRestoreCannotMutateAnExistingCore() {
    var active = populatedService();
    ErpState before = active.snapshot();
    var invalid =
        new ErpState(
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new ErpState.OrderSnapshot(
                    new OrderId("O-bad"),
                    new CustomerId("missing"),
                    List.of(new ErpState.LineSnapshot(new ProductId("missing"), new Quantity(1))),
                    com.example.erp.domain.OrderState.NEW)));

    assertThrows(MissingRecordException.class, () -> ErpService.restore(invalid));
    assertEquals(before, active.snapshot());
  }

  private static ErpService populatedService() {
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var inventory = new Inventory(products);
    var orders = new OrderBook(products, customers);
    var erp = new ErpService(products, customers, inventory, orders);
    var productId = new ProductId("P-1");
    var customerId = new CustomerId("C-1");
    var orderId = new OrderId("O-1");
    erp.createProduct(productId, new Name("Inspectable Widget"));
    erp.createCustomer(customerId, new Name("Ada Lovelace"));
    erp.receiveStock(productId, new Quantity(9));
    erp.createOrder(orderId, customerId, List.of(new OrderLine(productId, new Quantity(4))));
    erp.allocateOrder(orderId);
    erp.fulfillOrder(orderId);
    return erp;
  }
}
