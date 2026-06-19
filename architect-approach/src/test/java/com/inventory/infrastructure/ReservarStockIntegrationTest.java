package com.inventory.infrastructure;

import com.inventory.application.ReservarStockUseCase;
import com.inventory.domain.Producto;
import com.inventory.domain.ProductoId;
import com.inventory.domain.ProductoRepository;
import com.inventory.domain.Stock;
import com.inventory.infrastructure.persistence.ProductoJpaRepository;
import com.inventory.infrastructure.web.ErrorResponse;
import com.inventory.infrastructure.web.ProductoResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ReservarStockIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("inventory")
            .withUsername("inventory")
            .withPassword("inventory");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    ProductoRepository repository;

    @Autowired
    ProductoJpaRepository jpaRepository;

    @AfterEach
    void limpiar() {
        jpaRepository.deleteAll();
    }

    private UUID crearProducto(long stockInicial) {
        ProductoId id = ProductoId.generate();
        repository.guardar(Producto.crear(id, "Producto Test", Stock.of(stockInicial)));
        return id.value();
    }

    @Test
    void reservar_exitoso_retorna200_y_decrementa_stock() {
        UUID id = crearProducto(5);

        ResponseEntity<ProductoResponse> respuesta = rest.postForEntity(
                "/productos/" + id + "/reservar", null, ProductoResponse.class);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().stock()).isEqualTo(4);
    }

    @Test
    void reservar_stockAgotado_retorna400() {
        UUID id = crearProducto(0);

        ResponseEntity<ErrorResponse> respuesta = rest.postForEntity(
                "/productos/" + id + "/reservar", null, ErrorResponse.class);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(400);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().error()).isEqualTo("stock_insuficiente");
    }

    @Test
    void reservar_conflictoConcurrencia_retorna409() throws Exception {
        UUID id = crearProducto(1);

        int hilos = 100;
        ExecutorService exec = Executors.newFixedThreadPool(hilos);
        CountDownLatch listos = new CountDownLatch(hilos);
        CountDownLatch inicio = new CountDownLatch(1);

        AtomicInteger ok = new AtomicInteger();
        AtomicInteger bad = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        for (int i = 0; i < hilos; i++) {
            exec.submit(() -> {
                try {
                    listos.countDown();
                    inicio.await();
                    ResponseEntity<ProductoResponse> r = rest.postForEntity(
                            "/productos/" + id + "/reservar", null, ProductoResponse.class);
                    int status = r.getStatusCode().value();
                    if (status == 200) {
                        ok.incrementAndGet();
                    } else if (status == 400) {
                        bad.incrementAndGet();
                    } else if (status == 409) {
                        conflict.incrementAndGet();
                    }
                } catch (Exception ignored) {
                    // countDownLatch guarantees termination regardless
                }
            });
        }

        listos.await();
        inicio.countDown();
        exec.shutdown();
        exec.awaitTermination(30, TimeUnit.SECONDS);

        assertThat(ok.get())
                .as("exactamente una reserva debe tener exito")
                .isEqualTo(1);
        assertThat(conflict.get())
                .as("debe ocurrir al menos un 409 por conflicto de bloqueo optimista")
                .isGreaterThan(0);
        assertThat(ok.get() + bad.get() + conflict.get()).isEqualTo(hilos);
    }
}
