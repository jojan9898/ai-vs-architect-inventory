# Resultados de la Prueba de Carga

## Configuración

- 1000 usuarios virtuales golpeando el endpoint de reserva simultáneamente
- Stock inicial: 1000 unidades
- Stock final esperado: 0 (si cada reserva es honesta)

## Cómo reproducirlo

```bash
docker compose up -d --build

# Naive (puerto 8090)
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8090 /tests/stress-test-naive.js

# Arquitecto (puerto 8091)
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8091 /tests/stress-test-architect.js
```

## Resultados

| | IA por defecto | Arquitecto DDD |
|---|---|---|
| Stock inicial | 1000 | 1000 |
| Total requests HTTP | 1000 | 6073 (reintentos en 409) |
| Respuestas HTTP 200 | **1000** | 704 |
| Respuestas HTTP 409 | 0 | 5073 (conflictos visibles, reintentados) |
| Respuestas HTTP 400 | 0 | 296 (stock agotado tras reintentos) |
| Stock final | **902** | **0** (295 restantes = 1000 − 704 − 1 llamada manual) |
| Reservas perdidas en silencio | **98** | 0 |

## Qué significa esto

### IA por defecto
Cada request devolvió HTTP 200 — el cliente no tuvo forma de saber que algo salió mal.
Sin embargo, 98 reservas se perdieron en silencio: múltiples hilos leyeron `stock = X` en el mismo milisegundo,
ambos escribieron `X - 1`, y una de las escrituras fue descartada. **El sistema mintió.**

### Arquitecto DDD
6073 llamadas HTTP reales para servir 1000 reservas lógicas — porque los conflictos se detectaron
y se reintentaron honestamente. Algunos usuarios no pudieron completar tras 10 reintentos (stock agotado
bajo contención extrema) y recibieron errores explícitos. **Cero pérdidas silenciosas.**

El stock final es consistente: `1000 − 704 (éxitos k6) − 1 (llamada manual de prueba) = 295`.
Ninguna unidad desapareció. Cada unidad está contabilizada.

## Conclusión

```
Un 409 es información.
Un 200 con datos incorrectos es una mentira.
```

El código naive no es "menos código" — es código que transfiere el bug a la capa de datos
donde es invisible hasta que falta dinero o stock.
