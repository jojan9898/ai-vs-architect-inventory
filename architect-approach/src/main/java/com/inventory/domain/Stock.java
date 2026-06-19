package com.inventory.domain;

import java.util.Objects;

/**
 * Immutable Value Object representing available stock.
 *
 * Invariants enforced at construction:
 *  - cannot be negative
 *  - cannot hold fractional units (enforced by the primitive long type)
 *
 * Any operation that derives a new Stock returns a new instance; this
 * object is never mutated in place.
 */
public final class Stock {

    private final long unidades;

    private Stock(long unidades) {
        if (unidades < 0) {
            throw new IllegalArgumentException("Stock no puede ser negativo: " + unidades);
        }
        this.unidades = unidades;
    }

    public static Stock of(long unidades) {
        return new Stock(unidades);
    }

    public long unidades() {
        return unidades;
    }

    public boolean estaAgotado() {
        return unidades == 0L;
    }

    /**
     * Returns a new Stock with {@code cantidad} units reserved.
     *
     * @throws StockAgotadoException if there are not enough units
     * @throws IllegalArgumentException if cantidad is not positive
     */
    public Stock reservar(long cantidad) {
        if (cantidad <= 0L) {
            throw new IllegalArgumentException("La cantidad a reservar debe ser positiva: " + cantidad);
        }
        if (cantidad > unidades) {
            throw new StockAgotadoException(unidades, cantidad);
        }
        return new Stock(unidades - cantidad);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Stock s && s.unidades == unidades;
    }

    @Override
    public int hashCode() {
        return Objects.hash(unidades);
    }

    @Override
    public String toString() {
        return "Stock[unidades=" + unidades + "]";
    }
}
