package com.example.erp.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.InvalidOrderStateException;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.OrderState;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderWorkflowTest {
  private final ProductId firstProduct = new ProductId("P-1");
  private final ProductId secondProduct = new ProductId("P-2");
  private final CustomerId customer = new CustomerId("C-1");
  private ProductCatalog products;
  private CustomerCatalog customers;
  private Inventory inventory;
  private OrderBook orders;
  private ErpService erp;

  @BeforeEach
  void setUp() {
    products = new ProductCatalog();
    customers = new CustomerCatalog();
    inventory = new Inventory(products);
    orders = new OrderBook(products, customers);
    erp = new ErpService(products, customers, inventory, orders);
    erp.createProduct(firstProduct, new Name("Widget"));
    erp.createProduct(secondProduct, new Name("Gadget"));
    erp.createCustomer(customer, new Name("Ada"));
  }

  @Test
  void orderCreationValidatesReferencesAndIdentity() {
    var line = new OrderLine(firstProduct, new Quantity(1));
    erp.createOrder(new OrderId("O-1"), customer, List.of(line));

    assertThrows(
        DuplicateRecordException.class,
        () -> erp.createOrder(new OrderId("O-1"), customer, List.of(line)));
    assertThrows(
        MissingRecordException.class,
        () -> erp.createOrder(new OrderId("O-2"), new CustomerId("missing"), List.of(line)));
    assertThrows(
        MissingRecordException.class,
        () ->
            erp.createOrder(
                new OrderId("O-3"),
                customer,
                List.of(new OrderLine(new ProductId("missing"), new Quantity(1)))));
  }

  @Test
  void allocationDeductsMultiLineAndExactStock() {
    erp.receiveStock(firstProduct, new Quantity(5));
    erp.receiveStock(secondProduct, new Quantity(2));
    var orderId = createOrder(3, 2);

    erp.allocateOrder(orderId);

    assertEquals(OrderState.ALLOCATED, erp.findOrder(orderId).state());
    assertEquals(2, erp.availableStock(firstProduct));
    assertEquals(0, erp.availableStock(secondProduct));
    assertThrows(InvalidOrderStateException.class, () -> erp.allocateOrder(orderId));
    assertEquals(2, erp.availableStock(firstProduct));
  }

  @Test
  void shortageLeavesEveryStockEntryAndOrderUnchanged() {
    erp.receiveStock(firstProduct, new Quantity(5));
    erp.receiveStock(secondProduct, new Quantity(1));
    var orderId = createOrder(3, 2);

    assertThrows(InsufficientStockException.class, () -> erp.allocateOrder(orderId));

    assertEquals(5, erp.availableStock(firstProduct));
    assertEquals(1, erp.availableStock(secondProduct));
    assertEquals(OrderState.NEW, erp.findOrder(orderId).state());
  }

  @Test
  void duplicateProductLinesAreAggregatedBeforeAllocation() {
    erp.receiveStock(firstProduct, new Quantity(3));
    var orderId = new OrderId("O-1");
    erp.createOrder(
        orderId,
        customer,
        List.of(
            new OrderLine(firstProduct, new Quantity(2)),
            new OrderLine(firstProduct, new Quantity(2))));

    assertThrows(InsufficientStockException.class, () -> erp.allocateOrder(orderId));
    assertEquals(3, erp.availableStock(firstProduct));
  }

  @Test
  void fulfillmentRequiresAnAllocatedExistingOrderAndDoesNotDeductAgain() {
    erp.receiveStock(firstProduct, new Quantity(3));
    erp.receiveStock(secondProduct, new Quantity(2));
    var orderId = createOrder(3, 2);

    assertThrows(InvalidOrderStateException.class, () -> erp.fulfillOrder(orderId));
    erp.allocateOrder(orderId);
    erp.fulfillOrder(orderId);

    assertEquals(OrderState.FULFILLED, erp.findOrder(orderId).state());
    assertEquals(0, erp.availableStock(firstProduct));
    assertThrows(InvalidOrderStateException.class, () -> erp.fulfillOrder(orderId));
    assertThrows(MissingRecordException.class, () -> erp.fulfillOrder(new OrderId("missing")));
  }

  private OrderId createOrder(int firstQuantity, int secondQuantity) {
    var orderId = new OrderId("O-1");
    erp.createOrder(
        orderId,
        customer,
        List.of(
            new OrderLine(firstProduct, new Quantity(firstQuantity)),
            new OrderLine(secondProduct, new Quantity(secondQuantity))));
    return orderId;
  }
}
