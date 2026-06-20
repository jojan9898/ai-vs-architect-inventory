package com.inventory.domain.model;

public record Stock(int value) {

    public Stock {
        if (value < 0) {
            throw new IllegalArgumentException("stock cannot be negative");
        }
    }

    public boolean isEmpty() {
        return value == 0;
    }

    public Stock decrement() {
        return new Stock(value - 1);
    }
}
