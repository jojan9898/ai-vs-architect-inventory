package com.inventory.infrastructure.jpa;

import com.inventory.domain.model.Product;
import com.inventory.domain.model.Stock;
import com.inventory.domain.repository.ProductRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpa;

    ProductRepositoryAdapter(ProductJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return jpa.findById(id).map(ProductRepositoryAdapter::toDomain);
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = new ProductEntity(
                product.getId(),
                product.getName(),
                product.getStock().value(),
                product.getVersion());
        ProductEntity saved = jpa.save(entity);
        return toDomain(saved);
    }

    private static Product toDomain(ProductEntity e) {
        return new Product(e.getId(), e.name(), new Stock(e.stock()), e.version());
    }
}
