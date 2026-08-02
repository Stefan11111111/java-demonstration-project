package com.example.erp.application;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.SalesOrder;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OrderBook {
  private final ProductCatalog products;
  private final CustomerCatalog customers;
  private final Map<OrderId, SalesOrder> orders = new LinkedHashMap<>();

  public OrderBook(ProductCatalog products, CustomerCatalog customers) {
    this.products = products;
    this.customers = customers;
  }

  public SalesOrder create(OrderId id, CustomerId customerId, List<OrderLine> lines) {
    customers.require(customerId);
    lines.forEach(line -> products.require(line.productId()));
    SalesOrder order = new SalesOrder(id, customerId, lines);
    if (orders.putIfAbsent(id, order) != null) {
      throw new DuplicateRecordException("order", id.value());
    }
    return order;
  }

  public Optional<SalesOrder> find(OrderId id) {
    return Optional.ofNullable(orders.get(id));
  }

  public SalesOrder require(OrderId id) {
    return find(id).orElseThrow(() -> new MissingRecordException("order", id.value()));
  }

  public Collection<SalesOrder> all() {
    return ListCopy.copyOf(orders.values());
  }
}
