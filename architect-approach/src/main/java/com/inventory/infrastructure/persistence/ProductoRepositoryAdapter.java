package com.inventory.infrastructure.persistence;

import com.inventory.domain.Producto;
import com.inventory.domain.ProductoId;
import com.inventory.domain.ProductoRepository;
import com.inventory.domain.Stock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adapter that implements the domain {@link ProductoRepository} port
 * using Spring Data JPA.
 *
 * Responsibilities:
 *  - map the pure domain aggregate to/from the JPA entity
 *  - preserve the aggregate's version across the round-trip so that
 *    optimistic locking works (load version N -> save version N)
 *  - flush after saving so that optimistic lock conflicts surface
 *    deterministically inside this call (and the returned aggregate
 *    reflects the post-increment version) rather than at commit time
 */
@Repository
public class ProductoRepositoryAdapter implements ProductoRepository {

    private final ProductoJpaRepository jpaRepository;

    public ProductoRepositoryAdapter(ProductoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Producto> buscarPorId(ProductoId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Producto guardar(Producto producto) {
        ProductoJpaEntity saved = jpaRepository.save(toJpa(producto));
        jpaRepository.flush();
        return toDomain(saved);
    }

    @Override
    public boolean existePorId(ProductoId id) {
        return jpaRepository.existsById(id.value());
    }

    private Producto toDomain(ProductoJpaEntity entity) {
        return new Producto(
                ProductoId.of(entity.getId()),
                entity.getNombre(),
                Stock.of(entity.getStock()),
                entity.getVersion()
        );
    }

    private ProductoJpaEntity toJpa(Producto producto) {
        return new ProductoJpaEntity(
                producto.id().value(),
                producto.nombre(),
                producto.stock().unidades(),
                producto.version()
        );
    }
}
