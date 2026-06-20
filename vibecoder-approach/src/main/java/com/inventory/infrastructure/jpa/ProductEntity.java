package com.inventory.infrastructure.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "products")
class ProductEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Version
    private Long version;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int stock;

    protected ProductEntity() {
    }

    ProductEntity(UUID id, String name, int stock, Long version) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.version = version;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return version == null;
    }

    Long version() {
        return version;
    }

    String name() {
        return name;
    }

    int stock() {
        return stock;
    }
}
