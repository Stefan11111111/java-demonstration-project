package com.example.erp.domain;

public final class InvalidOrderStateException extends IllegalStateException {
  public InvalidOrderStateException(OrderId orderId, OrderState actual, String operation) {
    super("order " + orderId.value() + " cannot be " + operation + " while " + actual);
  }
}
