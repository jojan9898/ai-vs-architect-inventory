package com.example.inventory.presentation.dto;

import com.example.inventory.domain.model.Product;

import java.util.UUID;

public record ProductResponse(UUID id, String name, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id().value(),
                product.name(),
                product.stock().value()
        );
    }
}
