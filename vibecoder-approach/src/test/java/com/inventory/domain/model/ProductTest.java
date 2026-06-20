package com.inventory.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.inventory.domain.exception.InsufficientStockException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProductTest {

    private static final UUID ID = UUID.randomUUID();

    @Test
    void reserve_decrements_stock_by_one() {
        Product p = new Product(ID, "Widget", new Stock(10));
        p.reserve();
        assertThat(p.getStock().value()).isEqualTo(9);
    }

    @Test
    void reserve_when_stock_is_zero_is_rejected() {
        Product p = new Product(ID, "Widget", new Stock(0));
        assertThatThrownBy(p::reserve)
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void reserve_repeated_until_empty_stops_at_zero() {
        Product p = new Product(ID, "Widget", new Stock(3));
        p.reserve();
        p.reserve();
        p.reserve();
        assertThat(p.getStock().value()).isZero();
        assertThatThrownBy(p::reserve).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void null_id_is_rejected() {
        assertThatThrownBy(() -> new Product(null, "Widget", new Stock(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blank_name_is_rejected() {
        assertThatThrownBy(() -> new Product(ID, "  ", new Stock(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_stock_is_rejected() {
        assertThatThrownBy(() -> new Product(ID, "Widget", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void products_equal_by_id() {
        UUID id = UUID.randomUUID();
        Product a = new Product(id, "A", new Stock(1));
        Product b = new Product(id, "B", new Stock(2));
        assertThat(a).isEqualTo(b);
    }
}
