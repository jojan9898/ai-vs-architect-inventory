# Resultados — Vibecoder+skills vs Architect (Inventory)

## El experimento

200 usuarios concurrentes hacen 1500 reservas sobre un producto con 1000 unidades.
**El invariante: el stock nunca queda negativo (no hay oversell).** Exactamente 1000
reservas pueden tener éxito; el resto debe rechazarse. Un *lost update* dejaría que
dos requests lean el mismo stock y ambos descuenten — vendiendo de más (stock negativo)
o perdiendo reservas.

## Cómo reproducir

```bash
docker compose up -d --build
# vibecoder (:8090, endpoint /products)
docker run --rm --network host -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8090 -e PATH_PREFIX=/products \
  -e PRODUCT_ID=a0000000-0000-0000-0000-000000000001 /tests/stress-test.js
# architect (:8091, endpoint /api/products)
docker run --rm --network host -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8091 -e PATH_PREFIX=/api/products \
  -e PRODUCT_ID=c0a80001-0000-0000-0000-000000000001 /tests/stress-test.js
```

## Resultados reales

| | Vibecoder + skills | Architect |
|---|---|---|
| **Stock final (debe ser 0, nunca < 0)** | **0 ✅** | **0 ✅** |
| Oversell (stock negativo) | **0** | **0** |
| Requests totales (con reintentos 409) | 8836 | 8703 |
| Tests | 23 ✅ | 23 ✅ |

Ambos terminan exactamente en 0: las 1000 unidades se reservaron sin vender de más.
Los dos aplicaron `@Version` (optimistic locking); el exceso de requests sobre el
endpoint devolvió 409 y se reintentó. Nadie sobrescribió en silencio.

En la versión vieja de esta serie, el enfoque naive (sin locking) dejaba el stock en
valores inconsistentes — reservas que se perdían o stock que quedaba por debajo de 0.
Las skills `java-concurrency-integrity` le dieron al vibecoder la misma defensa sin
que el prompt mencionara locking.
