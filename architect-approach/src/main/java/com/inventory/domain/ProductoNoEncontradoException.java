package com.inventory.domain;

/**
 * Raised when a Producto cannot be found by its identifier.
 */
public final class ProductoNoEncontradoException extends RuntimeException {

    private final ProductoId id;

    public ProductoNoEncontradoException(ProductoId id) {
        super("Producto no encontrado: " + id);
        this.id = id;
    }

    public ProductoId id() {
        return id;
    }
}
