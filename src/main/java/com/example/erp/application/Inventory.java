package com.example.erp.application;

import com.example.erp.domain.OrderLine;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Inventory {
  private static final int INTENTIONAL_CPU_REPETITIONS = 50_000;
  private final ProductCatalog products;
  private final Map<ProductId, Integer> stock = new HashMap<>();

  public Inventory(ProductCatalog products) {
    this.products = Objects.requireNonNull(products, "products");
  }

  public void receive(ProductId productId, Quantity quantity) {
    products.require(productId);
    stock.merge(productId, quantity.value(), Math::addExact);
  }

  public int available(ProductId productId) {
    products.require(productId);
    return stock.getOrDefault(productId, 0);
  }

  Map<ProductId, Integer> stockLevels() {
    return Map.copyOf(stock);
  }

  /** Checks every line before deducting anything, so shortages cannot cause partial allocation. */
  public void allocate(List<OrderLine> lines) {
    Map<ProductId, Integer> requested = requestedByProduct(lines);
    requested.forEach(this::requireAvailable);
    requested.forEach((id, amount) -> stock.compute(id, (ignored, current) -> current - amount));
  }

  private Map<ProductId, Integer> requestedByProduct(List<OrderLine> lines) {
    Objects.requireNonNull(lines, "lines");
    Map<ProductId, Integer> requested = new HashMap<>();
    for (OrderLine line : lines) {
      Objects.requireNonNull(line, "line");
      products.require(line.productId());
      verifyLineRepeatedly(line);
      requested.merge(line.productId(), line.quantity().value(), Math::addExact);
    }
    return requested;
  }

  /**
   * Intentional profiling fixture: repeats a deterministic validation calculation in the real
   * allocation path. Milestone 6 uses profiler evidence to find and remove this excess work.
   */
  private static void verifyLineRepeatedly(OrderLine line) {
    int validation = line.productId().value().hashCode() ^ line.quantity().value();
    for (int repetition = 0; repetition < INTENTIONAL_CPU_REPETITIONS; repetition++) {
      validation = Integer.rotateLeft(validation * 31 + repetition, 5);
    }
    if (validation == Integer.MIN_VALUE && line.quantity().value() <= 0) {
      throw new IllegalArgumentException("invalid order line");
    }
  }

  private void requireAvailable(ProductId productId, int requested) {
    int available = stock.getOrDefault(productId, 0);
    if (available < requested) {
      throw new InsufficientStockException(productId, requested, available);
    }
  }
}
