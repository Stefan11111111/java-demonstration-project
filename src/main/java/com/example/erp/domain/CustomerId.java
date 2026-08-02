package com.example.erp.domain;

/** A customer's stable identity. */
public record CustomerId(String value) {
  public CustomerId {
    value = RequiredText.require(value, "customer identifier");
  }
}
