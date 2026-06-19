package com.inventory.domain;

import java.util.Optional;

/**
 * Port (repository interface) owned by the domain layer.
 *
 * The domain defines the contract; the infrastructure layer provides the
 * JPA adapter implementation. This keeps the domain decoupled from any
 * persistence technology.
 */
public interface ProductoRepository {

    Optional<Producto> buscarPorId(ProductoId id);

    Producto guardar(Producto producto);

    boolean existePorId(ProductoId id);
}
