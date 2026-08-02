package com.example.erp.domain;

/** A sales order's stable identity. */
public record OrderId(String value) {
  public OrderId {
    value = RequiredText.require(value, "order identifier");
  }
}
