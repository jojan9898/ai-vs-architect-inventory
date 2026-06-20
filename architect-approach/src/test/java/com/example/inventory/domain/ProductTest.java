package com.example.inventory.domain;

import com.example.inventory.domain.model.InsufficientStockException;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.Stock;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private static final UUID FIXED_ID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");

    @Test
    void reserveOneDecrementsStock() {
        Product product = new Product(ProductId.of(FIXED_ID), "Laptop", Stock.of(100));
        product.reserveOne();
        assertEquals(99, product.stock().value());
    }

    @Test
    void reserveOneOnEmptyStockThrows() {
        Product product = new Product(ProductId.of(FIXED_ID), "Laptop", Stock.of(0));
        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                product::reserveOne
        );
        assertEquals(FIXED_ID, ex.productId());
    }

    @Test
    void reserveExactlyTheLastUnit() {
        Product product = new Product(ProductId.of(FIXED_ID), "Laptop", Stock.of(1));
        product.reserveOne();
        assertEquals(0, product.stock().value());
        assertTrue(product.stock().isEmpty());
    }

    @Test
    void stockNeverGoesNegative() {
        Product product = new Product(ProductId.of(FIXED_ID), "Laptop", Stock.of(1));
        product.reserveOne();
        assertThrows(InsufficientStockException.class, product::reserveOne);
        assertEquals(0, product.stock().value());
    }

    @Test
    void rejectsNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", Stock.of(10)));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(ProductId.of(FIXED_ID), "", Stock.of(10)));
    }

    @Test
    void rejectsNullStock() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(ProductId.of(FIXED_ID), "Laptop", null));
    }
}
