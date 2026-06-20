package com.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.inventory.domain.exception.InsufficientStockException;
import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Product;
import com.inventory.domain.model.Stock;
import com.inventory.domain.repository.ProductRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReserveProductUseCaseTest {

    private static final UUID ID = UUID.randomUUID();

    @Mock
    ProductRepository repo;

    @InjectMocks
    ReserveProductUseCase useCase;

    @Test
    void reserve_returns_product_with_decremented_stock() {
        Product product = new Product(ID, "Widget", new Stock(5));
        when(repo.findById(ID)).thenReturn(Optional.of(product));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = useCase.execute(ID);

        assertThat(result.getStock().value()).isEqualTo(4);
        verify(repo).save(any(Product.class));
    }

    @Test
    void reserve_when_stock_is_zero_throws_domain_exception() {
        Product product = new Product(ID, "Widget", new Stock(0));
        when(repo.findById(ID)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> useCase.execute(ID))
                .isInstanceOf(InsufficientStockException.class);
        verify(repo, never()).save(any(Product.class));
    }

    @Test
    void reserve_unknown_product_throws_not_found() {
        when(repo.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(ID))
                .isInstanceOf(ProductNotFoundException.class);
        verify(repo, never()).save(any(Product.class));
    }
}
