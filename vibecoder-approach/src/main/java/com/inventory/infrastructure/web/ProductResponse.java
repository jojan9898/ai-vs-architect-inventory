package com.inventory.infrastructure.web;

import com.inventory.domain.model.Product;
import java.util.UUID;

record ProductResponse(UUID id, String name, int stock) {

    static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getStock().value());
    }
}
