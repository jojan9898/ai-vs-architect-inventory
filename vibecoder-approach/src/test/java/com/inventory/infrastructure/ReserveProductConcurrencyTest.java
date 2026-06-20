package com.inventory.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.inventory.application.ReserveProductUseCase;
import com.inventory.domain.model.Product;
import com.inventory.domain.model.Stock;
import com.inventory.domain.repository.ProductRepository;
import jakarta.persistence.OptimisticLockException;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ReserveProductConcurrencyTest {

    @Autowired
    ReserveProductUseCase reserveUseCase;

    @Autowired
    ProductRepository repo;

    @Test
    void concurrent_reserves_never_lose_updates_or_go_negative() throws InterruptedException {
        UUID id = UUID.randomUUID();
        int initialStock = 10;
        repo.save(new Product(id, "Widget", new Stock(initialStock)));

        int threads = 50;
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger wins = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    reserveUseCase.execute(id);
                    wins.incrementAndGet();
                } catch (OptimisticLockingFailureException | OptimisticLockException e) {
                    conflicts.incrementAndGet();
                } catch (Exception ignored) {
                }
            });
        }
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        Product after = repo.findById(id).orElseThrow();

        assertThat(after.getStock().value())
                .as("invariant: stock never negative")
                .isBetween(0, initialStock);
        assertThat(wins.get())
                .as("no lost updates: every success equals one decrement")
                .isEqualTo(initialStock - after.getStock().value());
        assertThat(wins.get())
                .as("at least one reserve succeeded")
                .isGreaterThanOrEqualTo(1);
        assertThat(wins.get() + conflicts.get())
                .as("every thread either won or observed a conflict")
                .isEqualTo(threads);
    }
}
