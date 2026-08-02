package com.example.erp.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ValueTypesTest {
  @Test
  void identifiersAndNamesHaveValueSemantics() {
    assertEquals(new ProductId("P-1"), new ProductId("P-1"));
    assertEquals(new CustomerId("C-1"), new CustomerId("C-1"));
    assertEquals(new OrderId("O-1"), new OrderId("O-1"));
    assertEquals(new Name("Widget"), new Name("Widget"));
    assertEquals(new Quantity(2), new Quantity(2));
  }

  @Test
  void requiredTextRejectsNullAndBlankValues() {
    assertThrows(IllegalArgumentException.class, () -> new ProductId(null));
    assertThrows(IllegalArgumentException.class, () -> new CustomerId(" "));
    assertThrows(IllegalArgumentException.class, () -> new OrderId(""));
    assertThrows(IllegalArgumentException.class, () -> new Name("\t"));
  }

  @Test
  void quantityRejectsNonPositiveValues() {
    assertThrows(IllegalArgumentException.class, () -> new Quantity(0));
    assertThrows(IllegalArgumentException.class, () -> new Quantity(-1));
  }
}
