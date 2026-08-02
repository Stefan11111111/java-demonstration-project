package com.example.erp.adapter.json;

import java.util.List;

record JsonState(
    List<JsonProduct> products,
    List<JsonCustomer> customers,
    List<JsonStock> stock,
    List<JsonOrder> orders) {
  record JsonProduct(String id, String name) {}

  record JsonCustomer(String id, String name) {}

  record JsonStock(String productId, int quantity) {}

  record JsonOrder(String id, String customerId, List<JsonLine> lines, String state) {}

  record JsonLine(String productId, int quantity) {}
}
