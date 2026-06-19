# IA vs Arquitecto — Reserva de Inventario

Una comparación empírica de dos enfoques para el mismo problema: una API de reserva de inventario bajo carga concurrente.

**La pregunta**: ¿importa cómo modelás el dominio, o alcanza con que el código funcione?

---

## El experimento

1000 usuarios intentan reservar 1 unidad de un producto con 1000 unidades en stock, simultáneamente.
El stock final debe ser exactamente **0**. Si no — el sistema perdió reservas en silencio.

---

## Dos enfoques

### `ai-default-approach` — Lo que la IA genera por defecto

El patrón estándar de Spring Boot que enseña cualquier tutorial:

```java
// findById → verificar → setStock → save
Product product = repository.findById(id).orElseThrow();
if (product.getStock() <= 0) throw new OutOfStockException();
product.setStock(product.getStock() - 1);
return repository.save(product);
```

Sin locking. Sin modelo de dominio. Dos requests que leen `stock = 5` en el mismo milisegundo
van a decrementar ambas a 4 — y ambas van a devolver HTTP 200. **Pérdida de datos silenciosa.**

### `architect-approach` — Guiado por conceptos DDD

- `Stock` es un **Objeto de Valor inmutable** — no puede ser negativo, validado en construcción
- `Producto` es una **Raíz del Agregado** — único punto de entrada para los cambios de estado
- `@Version` (Bloqueo Optimista de JPA) hace los conflictos concurrentes **visibles**
- Los conflictos devuelven **HTTP 409**, no 200 con datos incorrectos
- `ReservarStockUseCase` separa la lógica de negocio de la infraestructura

```
domain/
  Producto.java            ← Raíz del Agregado
  Stock.java               ← Objeto de Valor (inmutable, validado)
  ProductoRepository.java  ← puerto (interfaz pura Java, sin Spring)
application/
  ReservarStockUseCase.java
infrastructure/
  persistence/             ← adaptador JPA
  web/                     ← controlador + manejador de excepciones
```

---

## Cómo ejecutarlo

```bash
docker compose up -d --build

# Enfoque naive — puerto 8090
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8090 /tests/stress-test-naive.js

# Enfoque arquitecto — puerto 8091
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8091 /tests/stress-test-architect.js
```

Verificá el stock final en `GET /products/1` (naive) y haciendo un `POST /productos/00000000-0000-0000-0000-000000000001/reservar` (architect).

---

## Resultados

| | IA por defecto | Arquitecto DDD |
|---|---|---|
| Stock final bajo 1000 usuarios concurrentes | ≠ 0 (pérdida de datos) | = 0 |
| Respuestas HTTP 200 | 1000 (todas parecen bien) | 704 (solo las correctas) |
| Respuestas HTTP 409 | 0 | visibles (conflictos reintentados por el cliente) |
| Reservas perdidas en silencio | **98** | **0** |
| Modo de corrupción | **silencioso** | **imposible** |

El código naive compila, pasa tests unitarios y funciona perfecto para un solo usuario.
La condición de carrera solo aparece bajo carga concurrente — exactamente cuando más importa.

Un 409 es información. Un 200 con datos incorrectos es una mentira.

---

## Nota de honestidad

Ambas implementaciones fueron generadas por IA (GLM 5.2 vía opencode) en **sesiones separadas**.

**Limitación de este repo**: al prompt del `ai-default-approach` se le agregó la instrucción explícita `"do NOT add @Version"` para forzar el patrón naive. Eso no es completamente justo — le impedimos a la IA hacer su mejor trabajo.

En proyectos posteriores ([ai-vs-architect-turnos](https://github.com/jojan9898/ai-vs-architect-turnos)) se corrigió el enfoque: la sesión "vibecoder" recibe solo el requerimiento de negocio sin restricciones, con skills habilitadas. La sesión "arquitecto" recibe el diseño DDD explícito. Esa es la comparación honesta.

**Lo que sí vale de este repo**: el resultado final es real — stock 902 vs 0 — y refleja lo que produce el patrón `findById → save` sin bloqueo bajo concurrencia real.

La diferencia no es la capacidad de la IA. Es **qué le pedís que construya** — y saber qué pedir requiere entender el modelo de dominio primero.

El autor tiene conocimiento teórico de DDD (Contextos Delimitados, Raíces de Agregado, Objetos de Valor, Condiciones de Carrera) pero no es desarrollador Java. La dirección fue humana; el código fue de la máquina.

---

## Stack

- Java 21 + Spring Boot 3.x (Web + Data JPA)
- PostgreSQL 16
- k6 (Grafana) para pruebas de carga
- Docker + Docker Compose
