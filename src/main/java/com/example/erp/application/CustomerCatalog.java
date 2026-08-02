package com.example.erp.application;

import com.example.erp.domain.Customer;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class CustomerCatalog {
  private final Map<CustomerId, Customer> customers = new LinkedHashMap<>();

  public Customer create(CustomerId id, Name name) {
    Customer customer = new Customer(id, name);
    if (customers.putIfAbsent(id, customer) != null) {
      throw new DuplicateRecordException("customer", id.value());
    }
    return customer;
  }

  public Optional<Customer> find(CustomerId id) {
    return Optional.ofNullable(customers.get(id));
  }

  public Customer require(CustomerId id) {
    return find(id).orElseThrow(() -> new MissingRecordException("customer", id.value()));
  }

  public Collection<Customer> all() {
    return ListCopy.copyOf(customers.values());
  }
}
