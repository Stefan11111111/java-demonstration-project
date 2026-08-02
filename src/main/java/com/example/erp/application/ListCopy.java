package com.example.erp.application;

import java.util.Collection;
import java.util.List;

final class ListCopy {
  private ListCopy() {}

  static <T> List<T> copyOf(Collection<T> values) {
    return List.copyOf(values);
  }
}
