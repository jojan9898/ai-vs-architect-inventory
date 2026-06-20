package com.example.inventory.infrastructure.config;

import com.example.inventory.domain.ProductRepository;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.Stock;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {

    public static final UUID SEED_PRODUCT_ID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.findById(ProductId.of(SEED_PRODUCT_ID)).isEmpty()) {
            repository.save(new Product(
                    ProductId.of(SEED_PRODUCT_ID),
                    "Laptop Gaming",
                    Stock.of(1000)
            ));
        }
    }
}
