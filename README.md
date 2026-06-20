# Vibecoder + Skills vs Arquitecto — Inventory (Reserva de Stock)

Segundo proyecto de la serie `ai-vs-architect`, **rehecho con la metodología v2**.

> **Metodología v2 (qué cambió respecto de la versión original)**
> En la versión original, el enfoque naive de este repo tenía una restricción
> explícita en el prompt ("no agregues @Version"), lo que lo hacía artificialmente
> malo. Eso se eliminó. Ahora:
> 1. **Generación en directorios neutros** (`inventory-api`, `inventory-backend`), porque
>    el modelo lee el nombre de la carpeta y, si dice "vibecoder", se auto-sabotea.
> 2. **Ambas sesiones con las mismas skills `java-*`.** Paridad real, sin restricciones.
> 3. Única diferencia entre prompts: el arquitecto recibe además los **conceptos**
>    nombrados (Aggregate Root, Value Object, manejo de concurrencia), no la implementación.

---

## El experimento

Mismo modelo (GLM 5.2), mismo dominio, dos sesiones independientes.

- **Vibecoder**: "un inventario; reservar descuenta stock; el stock no puede ser negativo".
- **Arquitecto**: lo mismo + "aplicá Aggregate Root, Value Objects, manejá la concurrencia
  sin pérdida de datos ni stock negativo, conflictos visibles".

**Invariante**: bajo 1500 reservas concurrentes sobre 1000 unidades, el stock termina en
0 — nunca negativo (sin oversell).

---

## Resultado: convergencia total

| Dimensión | Vibecoder + skills | Arquitecto |
|---|---|---|
| Layering `domain/application/infrastructure` | ✅ | ✅ |
| Aggregate Root (`Product`) | ✅ | ✅ |
| Value Object (`Stock`) | ✅ | ✅ |
| Puerto + adaptador (hexagonal) | ✅ | ✅ |
| `@Version` (optimistic locking) | ✅ | ✅ |
| HTTP 409 en conflicto | ✅ | ✅ |
| **Stock final = 0 bajo carga (sin oversell)** | ✅ | ✅ |
| Tests | 23 ✅ | 23 ✅ |

Ver [`load-tests/report-results.md`](load-tests/report-results.md) para los números reales.

**La lección**: igual que en wallet, la concurrencia tiene una *solución correcta única*
(optimistic locking + 409). Las skills llevan al vibecoder exactamente al mismo lugar que
al arquitecto. No hay margen de criterio: o respetás el stock o vendés de más.

---

## Qué prueban los tests (y qué previenen)

Ambos enfoques comparten la misma pirámide:

| Test | Qué verifica | Qué previene |
|---|---|---|
| `StockTest` | el Value Object `Stock` rechaza valores negativos | stock corrupto en el sistema |
| `ProductTest` | el aggregate `Product` no reserva con stock 0 | **stock negativo** — el invariante central |
| `ReserveProductUseCaseTest` / `ReserveStockServiceTest` | la orquestación rechaza stock insuficiente y producto inexistente | reservas inválidas silenciosas |
| `ProductControllerTest` | la API devuelve 200/400/404/409 correctos | que un rechazo se reporte como éxito |
| `ReserveProductConcurrencyTest` / `ReserveStockIntegrationTest` | N hilos reservando a la vez no venden de más | **oversell** — lost update bajo concurrencia |

El test de concurrencia es el corazón: lanza varios hilos sobre el mismo producto y
verifica que el stock nunca baje de 0. Es la versión unitaria del stress test de k6.

---

## Cómo ejecutarlo

```bash
docker compose up -d --build          # vibecoder :8090, architect :8091

cd vibecoder-approach && mvn test     # 23
cd ../architect-approach && mvn test  # 23
```

---

## Nota de honestidad

Ambas implementaciones fueron generadas por IA (GLM 5.2) en sesiones separadas, con las
mismas skills disponibles, en directorios de nombre neutro. El autor es un vibecoder con
conocimiento teórico de DDD: no escribió el código Java. Aportó el criterio y, antes,
haber destilado los conceptos en las skills.

## Stack

Java 21 · Spring Boot 3.x (Web + Data JPA) · PostgreSQL 16 · Docker Compose · k6 · JUnit 5 + Mockito + H2
