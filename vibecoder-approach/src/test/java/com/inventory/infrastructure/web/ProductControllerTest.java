package com.inventory.infrastructure.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.inventory.application.GetProductUseCase;
import com.inventory.application.ReserveProductUseCase;
import com.inventory.domain.exception.InsufficientStockException;
import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Product;
import com.inventory.domain.model.Stock;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final UUID ID = UUID.fromString("a0000000-0000-0000-0000-000000000001");

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ReserveProductUseCase reserveUseCase;

    @MockBean
    GetProductUseCase getUseCase;

    @Test
    void get_product_returns_200_with_stock() throws Exception {
        when(getUseCase.execute(ID)).thenReturn(new Product(ID, "Widget", new Stock(1000)));

        mockMvc.perform(get("/products/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.stock").value(1000));
    }

    @Test
    void reserve_returns_200_with_decremented_stock() throws Exception {
        when(reserveUseCase.execute(ID)).thenReturn(new Product(ID, "Widget", new Stock(999)));

        mockMvc.perform(post("/products/" + ID + "/reserve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(999));
    }

    @Test
    void reserve_when_stock_zero_returns_400() throws Exception {
        when(reserveUseCase.execute(ID)).thenThrow(new InsufficientStockException(ID));

        mockMvc.perform(post("/products/" + ID + "/reserve"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));
    }

    @Test
    void reserve_unknown_product_returns_404() throws Exception {
        when(reserveUseCase.execute(ID)).thenThrow(new ProductNotFoundException(ID));

        mockMvc.perform(post("/products/" + ID + "/reserve"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @Test
    void reserve_on_version_conflict_returns_409() throws Exception {
        when(reserveUseCase.execute(ID))
                .thenThrow(new OptimisticLockingFailureException("conflict"));

        mockMvc.perform(post("/products/" + ID + "/reserve"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }
}
