package com.example.erp.adapter.local;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.erp.application.FulfillmentCheckException;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import com.example.erp.domain.SalesOrder;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class DelayingFulfillmentCheckTest {
  @Test
  void restoresInterruptStatusWhenBlockingIsInterrupted() {
    var check = new DelayingFulfillmentCheck(Duration.ofMillis(1));
    var order =
        new SalesOrder(
            new OrderId("O-1"),
            new CustomerId("C-1"),
            List.of(new OrderLine(new ProductId("P-1"), new Quantity(1))));
    Thread.currentThread().interrupt();
    try {
      assertThrows(FulfillmentCheckException.class, () -> check.verify(order));
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }
  }
}
