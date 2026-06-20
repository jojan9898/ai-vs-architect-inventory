package com.example.inventory.domain;

import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;

import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(ProductId id);

    Product save(Product product);
}
