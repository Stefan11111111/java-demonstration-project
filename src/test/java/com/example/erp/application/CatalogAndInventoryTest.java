package com.example.erp.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;
import org.junit.jupiter.api.Test;

class CatalogAndInventoryTest {
  @Test
  void catalogsCreateFindAndRejectDuplicates() {
    var products = new ProductCatalog();
    var customers = new CustomerCatalog();
    var productId = new ProductId("P-1");
    var customerId = new CustomerId("C-1");

    products.create(productId, new Name("Widget"));
    customers.create(customerId, new Name("Ada"));

    assertEquals("Widget", products.require(productId).name().value());
    assertEquals("Ada", customers.require(customerId).name().value());
    assertTrue(products.find(new ProductId("missing")).isEmpty());
    assertTrue(customers.find(new CustomerId("missing")).isEmpty());
    assertThrows(
        DuplicateRecordException.class, () -> products.create(productId, new Name("Other")));
    assertThrows(
        DuplicateRecordException.class, () -> customers.create(customerId, new Name("Other")));
    assertThrows(UnsupportedOperationException.class, () -> products.all().clear());
  }

  @Test
  void inventoryReceivesAndInspectsKnownProducts() {
    var products = new ProductCatalog();
    var inventory = new Inventory(products);
    var productId = new ProductId("P-1");
    products.create(productId, new Name("Widget"));

    assertEquals(0, inventory.available(productId));
    inventory.receive(productId, new Quantity(3));
    inventory.receive(productId, new Quantity(2));
    assertEquals(5, inventory.available(productId));
  }

  @Test
  void inventoryRejectsUnknownProducts() {
    var inventory = new Inventory(new ProductCatalog());
    var missing = new ProductId("missing");

    assertThrows(MissingRecordException.class, () -> inventory.available(missing));
    assertThrows(MissingRecordException.class, () -> inventory.receive(missing, new Quantity(1)));
  }
}
