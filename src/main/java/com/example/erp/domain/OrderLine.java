package com.example.erp.domain;

import java.util.Objects;

public record OrderLine(ProductId productId, Quantity quantity) {
  public OrderLine {
    Objects.requireNonNull(productId, "productId");
    Objects.requireNonNull(quantity, "quantity");
  }
}
