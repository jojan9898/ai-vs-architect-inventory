package com.inventory.infrastructure.config;

import com.inventory.domain.Producto;
import com.inventory.domain.ProductoId;
import com.inventory.domain.ProductoRepository;
import com.inventory.domain.Stock;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/**
 * Seeds the database with an initial product on startup.
 *
 * A fixed UUID is used so that clients can address the product
 * deterministically (e.g. for demos and tests).
 */
@Configuration
public class DataSeeder {

    public static final UUID PRODUCTO_SEED_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Bean
    ApplicationRunner seedProducto(ProductoRepository repository) {
        return args -> {
            ProductoId id = ProductoId.of(PRODUCTO_SEED_ID);
            if (!repository.existePorId(id)) {
                repository.guardar(Producto.crear(id, "Producto Demo", Stock.of(1000)));
            }
        };
    }
}
