package com.inventory.infrastructure.web;

import com.inventory.domain.Producto;

/**
 * Read-only DTO returned by the REST API for a Producto.
 */
public record ProductoResponse(
        String id,
        String nombre,
        long stock,
        long version
) {
    public static ProductoResponse from(Producto producto) {
        return new ProductoResponse(
                producto.id().value().toString(),
                producto.nombre(),
                producto.stock().unidades(),
                producto.version() == null ? 0L : producto.version()
        );
    }
}
