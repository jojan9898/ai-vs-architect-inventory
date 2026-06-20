package com.inventory.application;

import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Product;
import com.inventory.domain.repository.ProductRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class GetProductUseCase {

    private final ProductRepository repo;

    public GetProductUseCase(ProductRepository repo) {
        this.repo = repo;
    }

    public Product execute(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
