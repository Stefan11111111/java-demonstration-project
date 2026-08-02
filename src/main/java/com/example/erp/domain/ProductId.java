package com.example.erp.domain;

/** A product's stable identity. */
public record ProductId(String value) {
  public ProductId {
    value = RequiredText.require(value, "product identifier");
  }
}
