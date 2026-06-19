package com.inventory.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object that identifies a Producto univocally.
 */
public final class ProductoId {

    private final UUID value;

    private ProductoId(UUID value) {
        this.value = Objects.requireNonNull(value, "ProductoId value no puede ser null");
    }

    public static ProductoId of(UUID value) {
        return new ProductoId(value);
    }

    public static ProductoId of(String value) {
        return new ProductoId(UUID.fromString(value));
    }

    public static ProductoId generate() {
        return new ProductoId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ProductoId p && p.value.equals(value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
