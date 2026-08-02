package com.example.erp.application;

import com.example.erp.domain.Name;
import com.example.erp.domain.Product;
import com.example.erp.domain.ProductId;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ProductCatalog {
  private final Map<ProductId, Product> products = new LinkedHashMap<>();

  public Product create(ProductId id, Name name) {
    Product product = new Product(id, name);
    if (products.putIfAbsent(id, product) != null) {
      throw new DuplicateRecordException("product", id.value());
    }
    return product;
  }

  public Optional<Product> find(ProductId id) {
    return Optional.ofNullable(products.get(id));
  }

  public Product require(ProductId id) {
    return find(id).orElseThrow(() -> new MissingRecordException("product", id.value()));
  }

  public Collection<Product> all() {
    return ListCopy.copyOf(products.values());
  }
}
