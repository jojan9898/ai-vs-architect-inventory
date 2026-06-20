package com.inventory.infrastructure.web;

import com.inventory.application.GetProductUseCase;
import com.inventory.application.ReserveProductUseCase;
import com.inventory.domain.model.Product;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
class ProductController {

    private final ReserveProductUseCase reserveUseCase;
    private final GetProductUseCase getUseCase;

    ProductController(ReserveProductUseCase reserveUseCase, GetProductUseCase getUseCase) {
        this.reserveUseCase = reserveUseCase;
        this.getUseCase = getUseCase;
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ProductResponse.from(getUseCase.execute(id)));
    }

    @PostMapping("/{id}/reserve")
    ResponseEntity<ProductResponse> reserve(@PathVariable UUID id) {
        Product updated = reserveUseCase.execute(id);
        return ResponseEntity.ok(ProductResponse.from(updated));
    }
}
