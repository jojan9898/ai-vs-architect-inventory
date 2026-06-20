package com.example.inventory.domain.model;

public record Stock(int value) {

    public Stock {
        if (value < 0)
            throw new IllegalArgumentException("Stock cannot be negative: " + value);
    }

    public static Stock of(int value) {
        return new Stock(value);
    }

    public Stock decrement() {
        return new Stock(value - 1);
    }

    public boolean isEmpty() {
        return value == 0;
    }
}
