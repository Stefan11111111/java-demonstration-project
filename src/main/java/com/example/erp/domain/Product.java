package com.example.erp.domain;

import java.util.Objects;

public record Product(ProductId id, Name name) {
  public Product {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
  }
}
