package com.inventory.domain.exception;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(UUID id) {
        super("Insufficient stock for product: " + id);
    }
}
