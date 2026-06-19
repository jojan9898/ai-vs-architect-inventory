package com.inventory.domain;

/**
 * Aggregate Root for the inventory bounded context.
 *
 * The Producto protects its own invariants: no external code can mutate
 * its state directly. The only way to change the stock is through the
 * {@link #reservar(long)} method, which delegates the invariant
 * enforcement to the Stock value object.
 *
 * The {@code version} field models the aggregate's lifecycle version and
 * is used by the infrastructure layer to implement optimistic locking
 * (JPA {@code @Version}). It is null for an aggregate that has not been
 * persisted yet.
 */
public final class Producto {

    private final ProductoId id;
    private final String nombre;
    private Stock stock;
    private final Long version;

    public Producto(ProductoId id, String nombre, Stock stock, Long version) {
        this.id = id;
        this.nombre = nombre;
        this.stock = stock;
        this.version = version;
    }

    public static Producto crear(ProductoId id, String nombre, Stock stock) {
        return new Producto(id, nombre, stock, null);
    }

    /**
     * Reserves {@code cantidad} units from the aggregate's stock.
     *
     * This is the only entry point that mutates the stock. It is the
     * aggregate's responsibility to guarantee that the resulting stock
     * never violates its invariants (non-negative, integral).
     *
     * @throws StockAgotadoException if there is not enough stock
     * @throws IllegalArgumentException if cantidad is not positive
     */
    public void reservar(long cantidad) {
        this.stock = stock.reservar(cantidad);
    }

    public ProductoId id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public Stock stock() {
        return stock;
    }

    public Long version() {
        return version;
    }
}
