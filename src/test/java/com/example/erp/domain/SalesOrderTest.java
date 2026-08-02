package com.example.erp.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SalesOrderTest {
  private static final OrderLine LINE = new OrderLine(new ProductId("P-1"), new Quantity(1));

  @Test
  void orderStartsNewAndDefensivelyCopiesLines() {
    var source = new ArrayList<>(List.of(LINE));
    var order = new SalesOrder(new OrderId("O-1"), new CustomerId("C-1"), source);
    source.clear();

    assertEquals(OrderState.NEW, order.state());
    assertEquals(List.of(LINE), order.lines());
    assertThrows(UnsupportedOperationException.class, () -> order.lines().clear());
  }

  @Test
  void orderMustHaveValidLines() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new SalesOrder(new OrderId("O-1"), new CustomerId("C-1"), List.of()));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SalesOrder(
                new OrderId("O-1"),
                new CustomerId("C-1"),
                java.util.Arrays.asList((OrderLine) null)));
  }

  @Test
  void transitionsAreExplicitAndOrdered() {
    var order = order();
    order.allocate();
    assertEquals(OrderState.ALLOCATED, order.state());
    order.fulfill();
    assertEquals(OrderState.FULFILLED, order.state());

    assertThrows(InvalidOrderStateException.class, order::fulfill);
    assertThrows(InvalidOrderStateException.class, order::allocate);
  }

  @Test
  void newOrderCannotBeFulfilled() {
    assertThrows(InvalidOrderStateException.class, order()::fulfill);
  }

  private static SalesOrder order() {
    return new SalesOrder(new OrderId("O-1"), new CustomerId("C-1"), List.of(LINE));
  }
}
