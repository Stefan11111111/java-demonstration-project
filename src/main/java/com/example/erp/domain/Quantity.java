package com.example.erp.domain;

/** A positive whole number of product units. */
public record Quantity(int value) {
  public Quantity {
    if (value <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
  }
}
