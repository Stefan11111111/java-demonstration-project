package com.example.erp.application;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderState;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.util.List;
import java.util.Objects;

/** Complete, immutable application state at a persistence boundary. */
public record ErpState(
    List<ProductSnapshot> products,
    List<CustomerSnapshot> customers,
    List<StockSnapshot> stock,
    List<OrderSnapshot> orders) {
  public ErpState {
    products = copy(products, "products");
    customers = copy(customers, "customers");
    stock = copy(stock, "stock");
    orders = copy(orders, "orders");
  }

  @Override
  public List<ProductSnapshot> products() {
    return products.stream().toList();
  }

  @Override
  public List<CustomerSnapshot> customers() {
    return customers.stream().toList();
  }

  @Override
  public List<StockSnapshot> stock() {
    return stock.stream().toList();
  }

  @Override
  public List<OrderSnapshot> orders() {
    return orders.stream().toList();
  }

  private static <T> List<T> copy(List<T> values, String name) {
    Objects.requireNonNull(values, name);
    if (values.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException(name + " must not contain null");
    }
    return List.copyOf(values);
  }

  public record ProductSnapshot(ProductId id, Name name) {
    public ProductSnapshot {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(name, "name");
    }
  }

  public record CustomerSnapshot(CustomerId id, Name name) {
    public CustomerSnapshot {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(name, "name");
    }
  }

  public record StockSnapshot(ProductId productId, int quantity) {
    public StockSnapshot {
      Objects.requireNonNull(productId, "productId");
      if (quantity < 0) {
        throw new IllegalArgumentException("stock quantity must not be negative");
      }
    }
  }

  public record OrderSnapshot(
      OrderId id, CustomerId customerId, List<LineSnapshot> lines, OrderState state) {
    public OrderSnapshot {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(customerId, "customerId");
      lines = copy(lines, "lines");
      if (lines.isEmpty()) {
        throw new IllegalArgumentException("an order must contain at least one line");
      }
      Objects.requireNonNull(state, "state");
    }

    @Override
    public List<LineSnapshot> lines() {
      return lines.stream().toList();
    }
  }

  public record LineSnapshot(ProductId productId, Quantity quantity) {
    public LineSnapshot {
      Objects.requireNonNull(productId, "productId");
      Objects.requireNonNull(quantity, "quantity");
    }
  }
}
