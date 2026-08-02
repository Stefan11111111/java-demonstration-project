package com.example.erp.adapter.local;

import com.example.erp.application.FulfillmentCheck;
import com.example.erp.application.FulfillmentCheckException;
import com.example.erp.domain.SalesOrder;
import java.time.Duration;
import java.util.Objects;

/** Deterministic, network-free simulation of a blocking external fulfillment check. */
public final class DelayingFulfillmentCheck implements FulfillmentCheck {
  private final Duration delay;
  private int completedChecks;

  public DelayingFulfillmentCheck(Duration delay) {
    this.delay = Objects.requireNonNull(delay, "delay");
    if (delay.isNegative() || delay.compareTo(Duration.ofMillis(100)) > 0) {
      throw new IllegalArgumentException("delay must be between 0 and 100 milliseconds");
    }
  }

  @Override
  public void verify(SalesOrder order) {
    Objects.requireNonNull(order, "order");
    try {
      Thread.sleep(delay);
      completedChecks++;
    } catch (InterruptedException failure) {
      Thread.currentThread().interrupt();
      throw new FulfillmentCheckException(
          "fulfillment check interrupted for order " + order.id().value(), failure);
    }
  }

  public int completedChecks() {
    return completedChecks;
  }
}
