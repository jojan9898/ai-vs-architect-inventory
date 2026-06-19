package com.inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ProductoJpaEntity}.
 */
public interface ProductoJpaRepository extends JpaRepository<ProductoJpaEntity, UUID> {
}
