package com.inventory.infrastructure.seed;

import com.inventory.domain.model.Product;
import com.inventory.domain.model.Stock;
import com.inventory.domain.repository.ProductRepository;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductSeedData implements CommandLineRunner {

    public static final UUID SEED_ID = UUID.fromString("a0000000-0000-0000-0000-000000000001");
    private static final String SEED_NAME = "Widget";
    private static final int SEED_STOCK = 1000;

    private final ProductRepository repo;

    public ProductSeedData(ProductRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.findById(SEED_ID).isPresent()) {
            return;
        }
        repo.save(new Product(SEED_ID, SEED_NAME, new Stock(SEED_STOCK)));
    }
}
