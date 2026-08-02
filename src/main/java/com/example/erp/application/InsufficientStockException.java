package com.example.erp.application;

import com.example.erp.domain.ProductId;

public final class InsufficientStockException extends IllegalStateException {
  public InsufficientStockException(ProductId productId, int requested, int available) {
    super(
        "insufficient stock for "
            + productId.value()
            + ": requested "
            + requested
            + ", available "
            + available);
  }
}
