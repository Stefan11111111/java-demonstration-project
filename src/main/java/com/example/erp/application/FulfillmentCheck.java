package com.example.erp.application;

import com.example.erp.domain.SalesOrder;

/** Core-owned boundary for an external check performed before fulfillment. */
@FunctionalInterface
public interface FulfillmentCheck {
  FulfillmentCheck NONE = ignored -> {};

  void verify(SalesOrder order);
}
