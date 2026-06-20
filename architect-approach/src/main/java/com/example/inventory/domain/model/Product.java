package com.example.inventory.domain.model;

public class Product {

    private final ProductId id;
    private final String name;
    private Stock stock;
    private Long version;

    public Product(ProductId id, String name, Stock stock) {
        this(id, name, stock, null);
    }

    public Product(ProductId id, String name, Stock stock, Long version) {
        if (id == null)
            throw new IllegalArgumentException("id is required");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name is required");
        if (stock == null)
            throw new IllegalArgumentException("stock is required");
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.version = version;
    }

    public void reserveOne() {
        if (stock.isEmpty())
            throw new InsufficientStockException(id.value());
        this.stock = stock.decrement();
    }

    public ProductId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Stock stock() {
        return stock;
    }

    public Long version() {
        return version;
    }
}
