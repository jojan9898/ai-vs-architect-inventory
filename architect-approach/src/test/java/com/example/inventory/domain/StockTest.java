package com.example.inventory.domain;

import com.example.inventory.domain.model.Stock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    @Test
    void rejectsNegativeValue() {
        assertThrows(IllegalArgumentException.class, () -> Stock.of(-1));
    }

    @Test
    void zeroIsAllowed() {
        Stock stock = Stock.of(0);
        assertEquals(0, stock.value());
        assertTrue(stock.isEmpty());
    }

    @Test
    void decrementReturnsNewInstance() {
        Stock original = Stock.of(5);
        Stock decremented = original.decrement();
        assertEquals(5, original.value());
        assertEquals(4, decremented.value());
        assertNotSame(original, decremented);
    }

    @Test
    void decrementToZeroIsAllowed() {
        Stock stock = Stock.of(1).decrement();
        assertEquals(0, stock.value());
        assertTrue(stock.isEmpty());
    }

    @Test
    void decrementBelowZeroThrows() {
        Stock stock = Stock.of(0);
        assertThrows(IllegalArgumentException.class, stock::decrement);
    }

    @Test
    void equalityByValue() {
        assertEquals(Stock.of(100), Stock.of(100));
        assertNotEquals(Stock.of(100), Stock.of(99));
    }
}
