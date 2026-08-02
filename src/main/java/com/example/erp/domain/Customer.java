package com.example.erp.domain;

import java.util.Objects;

public record Customer(CustomerId id, Name name) {
  public Customer {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
  }
}
