package com.example.erp.domain;

import java.util.List;
import java.util.Objects;

/** An order owns its lifecycle and exposes an immutable view of its lines. */
public final class SalesOrder {
  private final OrderId id;
  private final CustomerId customerId;
  private final List<OrderLine> lines;
  private OrderState state = OrderState.NEW;

  public SalesOrder(OrderId id, CustomerId customerId, List<OrderLine> lines) {
    this.id = Objects.requireNonNull(id, "id");
    this.customerId = Objects.requireNonNull(customerId, "customerId");
    Objects.requireNonNull(lines, "lines");
    if (lines.isEmpty()) {
      throw new IllegalArgumentException("an order must contain at least one line");
    }
    if (lines.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException("order lines must not contain null");
    }
    this.lines = List.copyOf(lines);
  }

  public OrderId id() {
    return id;
  }

  public CustomerId customerId() {
    return customerId;
  }

  public List<OrderLine> lines() {
    return lines;
  }

  public OrderState state() {
    return state;
  }

  public void allocate() {
    requireState(OrderState.NEW, "allocated");
    state = OrderState.ALLOCATED;
  }

  public void fulfill() {
    requireState(OrderState.ALLOCATED, "fulfilled");
    state = OrderState.FULFILLED;
  }

  private void requireState(OrderState required, String operation) {
    if (state != required) {
      throw new InvalidOrderStateException(id, state, operation);
    }
  }
}
