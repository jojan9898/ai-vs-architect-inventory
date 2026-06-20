package com.example.inventory.infrastructure;

import com.example.inventory.application.ReserveStockService;
import com.example.inventory.domain.ProductRepository;
import com.example.inventory.domain.model.InsufficientStockException;
import com.example.inventory.domain.model.Product;
import com.example.inventory.domain.model.ProductId;
import com.example.inventory.domain.model.Stock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ReserveStockIntegrationTest {

    private static final UUID SEED_ID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");

    @Autowired
    private ReserveStockService service;

    @Autowired
    private ProductRepository repository;

    @Test
    void reserveOneDecrementsStockInDatabase() {
        Product before = repository.findById(ProductId.of(SEED_ID)).orElseThrow();
        Product result = service.reserveOne(SEED_ID);
        Product after = repository.findById(ProductId.of(SEED_ID)).orElseThrow();

        assertEquals(before.stock().value() - 1, result.stock().value());
        assertEquals(before.stock().value() - 1, after.stock().value());
    }

    @Test
    void concurrentReservationsNeverProduceNegativeStock() throws Exception {
        Product product = repository.findById(ProductId.of(SEED_ID)).orElseThrow();
        int available = product.stock().value();
        int threads = Math.min(available, 200);

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger conflicts = new AtomicInteger(0);
        AtomicInteger insufficient = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startGate.await();
                    service.reserveOne(SEED_ID);
                    successes.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    conflicts.incrementAndGet();
                } catch (InsufficientStockException e) {
                    insufficient.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }

        startGate.countDown();
        for (Future<?> f : futures) {
            f.get(30, TimeUnit.SECONDS);
        }
        executor.shutdown();

        Product after = repository.findById(ProductId.of(SEED_ID)).orElseThrow();

        int totalFailures = conflicts.get() + insufficient.get();
        assertEquals(threads, successes.get() + totalFailures,
                "every request must be accounted for");
        assertTrue(after.stock().value() >= 0,
                "stock must never be negative, was: " + after.stock().value());
        assertEquals(available - successes.get(), after.stock().value(),
                "final stock must equal initial minus successful reservations");
        assertTrue(conflicts.get() > 0,
                "optimistic lock conflicts must be visible (not silent), got: " + conflicts.get());
    }

    @Test
    void reserveOnEmptyStockReturns400AndStockStaysZero() {
        ProductId pid = ProductId.of(UUID.randomUUID());
        repository.save(new com.example.inventory.domain.model.Product(
                pid, "Out-of-Stock Item", Stock.of(0)));

        assertThrows(InsufficientStockException.class, () -> service.reserveOne(pid.value()));

        Product after = repository.findById(pid).orElseThrow();
        assertEquals(0, after.stock().value());
    }
}
