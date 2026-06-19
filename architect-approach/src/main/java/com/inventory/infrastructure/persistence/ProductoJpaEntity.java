package com.inventory.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.Objects;
import java.util.UUID;

/**
 * JPA representation of a Producto. This is an infrastructure detail: the
 * domain aggregate (com.inventory.domain.Producto) knows nothing about
 * JPA. The adapter maps between the two.
 *
 * The {@code @Version} field enables JPA optimistic locking: when a row
 * is updated, Hibernate checks that the database version still matches
 * the in-memory version; otherwise it raises an
 * {@code OptimisticLockException} that Spring translates into
 * {@code ObjectOptimisticLockingFailureException}.
 */
@Entity
@Table(name = "productos")
public class ProductoJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "stock", nullable = false)
    private long stock;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected ProductoJpaEntity() {
        // required by JPA
    }

    public ProductoJpaEntity(UUID id, String nombre, long stock, Long version) {
        this.id = Objects.requireNonNull(id, "id no puede ser null");
        this.nombre = Objects.requireNonNull(nombre, "nombre no puede ser null");
        this.stock = stock;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public long getStock() {
        return stock;
    }

    public Long getVersion() {
        return version;
    }
}
