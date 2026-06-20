package com.inventory.domain.model;

import com.inventory.domain.exception.InsufficientStockException;
import java.util.Objects;
import java.util.UUID;

public class Product {

    private final UUID id;
    private final String name;
    private Stock stock;
    private final Long version;

    public Product(UUID id, String name, Stock stock) {
        this(id, name, stock, null);
    }

    public Product(UUID id, String name, Stock stock, Long version) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (stock == null) {
            throw new IllegalArgumentException("stock is required");
        }
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.version = version;
    }

    public void reserve() {
        if (stock.isEmpty()) {
            throw new InsufficientStockException(id);
        }
        this.stock = stock.decrement();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Stock getStock() {
        return stock;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
