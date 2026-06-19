package com.inventory.infrastructure.web;

import com.inventory.application.ReservarStockUseCase;
import com.inventory.domain.Producto;
import com.inventory.domain.ProductoId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ReservarStockUseCase reservarStockUseCase;

    public ProductoController(ReservarStockUseCase reservarStockUseCase) {
        this.reservarStockUseCase = reservarStockUseCase;
    }

    @PostMapping("/{id}/reservar")
    public ResponseEntity<ProductoResponse> reservar(@PathVariable UUID id) {
        Producto producto = reservarStockUseCase.ejecutar(ProductoId.of(id), 1L);
        return ResponseEntity.ok(ProductoResponse.from(producto));
    }
}
