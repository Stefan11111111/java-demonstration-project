package com.example.erp.domain;

/** A required human-readable name. */
public record Name(String value) {
  public Name {
    value = RequiredText.require(value, "name");
  }
}
