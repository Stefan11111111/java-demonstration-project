package com.example.erp.domain;

final class RequiredText {
  private RequiredText() {}

  static String require(String value, String description) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(description + " must not be null or blank");
    }
    return value;
  }
}
