package com.example.inventory.application;

import com.example.inventory.domain.ProductRepository;
import com.example.inventory.domain.model.InsufficientStockException;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.ProductNotFoundException;
import com.example.inventory.domain.model.Stock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReserveStockServiceTest {

    private static final UUID PRODUCT_UUID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ReserveStockService service;

    @Test
    void reserveOneDecrementsAndSaves() {
        Product product = new Product(ProductId.of(PRODUCT_UUID), "Laptop", Stock.of(100));
        when(repository.findById(ProductId.of(PRODUCT_UUID))).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.reserveOne(PRODUCT_UUID);

        assertEquals(99, result.stock().value());
        verify(repository).findById(ProductId.of(PRODUCT_UUID));
        verify(repository).save(any(Product.class));
    }

    @Test
    void reserveOneOnEmptyStockThrowsInsufficient() {
        Product product = new Product(ProductId.of(PRODUCT_UUID), "Laptop", Stock.of(0));
        when(repository.findById(ProductId.of(PRODUCT_UUID))).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> service.reserveOne(PRODUCT_UUID));
        verify(repository, never()).save(any());
    }

    @Test
    void reserveOneOnMissingProductThrowsNotFound() {
        when(repository.findById(ProductId.of(PRODUCT_UUID))).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.reserveOne(PRODUCT_UUID));
        verify(repository, never()).save(any());
    }
}
