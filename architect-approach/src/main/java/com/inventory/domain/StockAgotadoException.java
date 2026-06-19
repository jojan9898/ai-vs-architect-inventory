package com.inventory.domain;

/**
 * Raised when a reservation cannot be satisfied because there is not
 * enough stock available.
 */
public final class StockAgotadoException extends RuntimeException {

    private final long disponibles;
    private final long solicitadas;

    public StockAgotadoException(long disponibles, long solicitadas) {
        super("Stock insuficiente: solicitadas=" + solicitadas + ", disponibles=" + disponibles);
        this.disponibles = disponibles;
        this.solicitadas = solicitadas;
    }

    public long disponibles() {
        return disponibles;
    }

    public long solicitadas() {
        return solicitadas;
    }
}
