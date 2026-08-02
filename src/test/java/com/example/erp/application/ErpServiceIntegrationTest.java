package com.example.erp.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.OrderState;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import java.util.List;
import org.junit.jupiter.api.Test;

class ErpServiceIntegrationTest {
  @Test
  void completesCoreWorkflowWithoutAdapters() {
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var inventory = new Inventory(products);
    var orders = new OrderBook(products, customers);
    var erp = new ErpService(products, customers, inventory, orders);
    var productId = new ProductId("P-1");
    var customerId = new CustomerId("C-1");
    var orderId = new OrderId("O-1");

    erp.createProduct(productId, new Name("Widget"));
    erp.createCustomer(customerId, new Name("Ada"));
    erp.receiveStock(productId, new Quantity(10));
    erp.createOrder(orderId, customerId, List.of(new OrderLine(productId, new Quantity(4))));
    erp.allocateOrder(orderId);
    erp.fulfillOrder(orderId);

    assertEquals(OrderState.FULFILLED, erp.findOrder(orderId).state());
    assertEquals(6, erp.availableStock(productId));
  }
}
