package com.inventory.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class StockTest {

    @Test
    void zero_stock_is_valid() {
        assertThat(new Stock(0).value()).isZero();
    }

    @Test
    void positive_stock_is_valid() {
        assertThat(new Stock(1000).value()).isEqualTo(1000);
    }

    @Test
    void negative_stock_is_rejected() {
        assertThatThrownBy(() -> new Stock(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void decrement_returns_new_stock_decreased_by_one() {
        Stock s = new Stock(5).decrement();
        assertThat(s.value()).isEqualTo(4);
    }

    @Test
    void decrement_is_immutable() {
        Stock original = new Stock(5);
        original.decrement();
        assertThat(original.value()).isEqualTo(5);
    }

    @Test
    void decrement_from_zero_is_rejected() {
        assertThatThrownBy(() -> new Stock(0).decrement())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void empty_when_value_is_zero() {
        assertThat(new Stock(0).isEmpty()).isTrue();
        assertThat(new Stock(1).isEmpty()).isFalse();
    }
}
