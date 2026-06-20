package com.inventory.application;

import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Product;
import com.inventory.domain.repository.ProductRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReserveProductUseCase {

    private final ProductRepository repo;

    public ReserveProductUseCase(ProductRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Product execute(UUID id) {
        Product product = repo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.reserve();
        return repo.save(product);
    }
}
