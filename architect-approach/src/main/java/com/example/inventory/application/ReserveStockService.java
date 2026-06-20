package com.example.inventory.application;

import com.example.inventory.domain.ProductRepository;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.ProductNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ReserveStockService {

    private final ProductRepository repository;

    public ReserveStockService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Product reserveOne(UUID productId) {
        ProductId id = ProductId.of(productId);
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        product.reserveOne();
        return repository.save(product);
    }
}
