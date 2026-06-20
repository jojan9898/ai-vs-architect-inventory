package com.example.inventory.presentation;

import com.example.inventory.application.ReserveStockService;
import com.example.inventory.domain.model.Product;
import com.example.inventory.presentation.dto.ProductResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ReserveStockService reserveStockService;

    public ProductController(ReserveStockService reserveStockService) {
        this.reserveStockService = reserveStockService;
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<ProductResponse> reserve(@PathVariable UUID id) {
        Product product = reserveStockService.reserveOne(id);
        return ResponseEntity.ok(ProductResponse.from(product));
    }
}
