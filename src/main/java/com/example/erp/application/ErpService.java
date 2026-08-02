package com.example.erp.application;

import com.example.erp.domain.Customer;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderLine;
import com.example.erp.domain.Product;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import com.example.erp.domain.SalesOrder;
import java.util.List;
import java.util.Objects;

/** Narrow application facade for the framework-independent ERP workflow. */
public final class ErpService {
  private final ProductCatalog products;
  private final CustomerCatalog customers;
  private final Inventory inventory;
  private final OrderBook orders;

  public ErpService(
      ProductCatalog products, CustomerCatalog customers, Inventory inventory, OrderBook orders) {
    this.products = Objects.requireNonNull(products, "products");
    this.customers = Objects.requireNonNull(customers, "customers");
    this.inventory = Objects.requireNonNull(inventory, "inventory");
    this.orders = Objects.requireNonNull(orders, "orders");
  }

  public Product createProduct(ProductId id, Name name) {
    return products.create(id, name);
  }

  public Customer createCustomer(CustomerId id, Name name) {
    return customers.create(id, name);
  }

  public void receiveStock(ProductId id, Quantity quantity) {
    inventory.receive(id, quantity);
  }

  public int availableStock(ProductId id) {
    return inventory.available(id);
  }

  public SalesOrder createOrder(OrderId id, CustomerId customerId, List<OrderLine> lines) {
    return orders.create(id, customerId, lines);
  }

  public SalesOrder findOrder(OrderId id) {
    return orders.require(id);
  }

  public void allocateOrder(OrderId id) {
    SalesOrder order = orders.require(id);
    if (order.state() != com.example.erp.domain.OrderState.NEW) {
      order.allocate();
    }
    inventory.allocate(order.lines());
    order.allocate();
  }

  public void fulfillOrder(OrderId id) {
    orders.require(id).fulfill();
  }
}
