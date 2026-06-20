package com.example.inventory.presentation;

import com.example.inventory.application.ReserveStockService;
import com.example.inventory.domain.model.InsufficientStockException;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.ProductNotFoundException;
import com.example.inventory.domain.model.Stock;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final UUID PRODUCT_UUID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReserveStockService service;

    @Test
    void reserveReturns200WithUpdatedProduct() throws Exception {
        Product product = new Product(ProductId.of(PRODUCT_UUID), "Laptop Gaming", Stock.of(999));
        when(service.reserveOne(PRODUCT_UUID)).thenReturn(product);

        mockMvc.perform(post("/api/products/{id}/reserve", PRODUCT_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PRODUCT_UUID.toString()))
                .andExpect(jsonPath("$.name").value("Laptop Gaming"))
                .andExpect(jsonPath("$.stock").value(999));
    }

    @Test
    void reserveOnEmptyStockReturns400() throws Exception {
        when(service.reserveOne(PRODUCT_UUID))
                .thenThrow(new InsufficientStockException(PRODUCT_UUID));

        mockMvc.perform(post("/api/products/{id}/reserve", PRODUCT_UUID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void reserveOnMissingProductReturns404() throws Exception {
        when(service.reserveOne(PRODUCT_UUID))
                .thenThrow(new ProductNotFoundException(PRODUCT_UUID));

        mockMvc.perform(post("/api/products/{id}/reserve", PRODUCT_UUID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @Test
    void reserveOnConcurrentModificationReturns409() throws Exception {
        when(service.reserveOne(PRODUCT_UUID))
                .thenThrow(new OptimisticLockException("Concurrent modification"));

        mockMvc.perform(post("/api/products/{id}/reserve", PRODUCT_UUID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").exists());
    }
}
