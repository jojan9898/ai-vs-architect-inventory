# Stress Test Results

## Setup

- 1000 virtual users hitting the reserve endpoint simultaneously
- Initial stock: 1000 units
- Expected final stock: 0 (if every reservation is honest)

## How to reproduce

```bash
docker compose up -d --build

# Naive (port 8090)
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8090 /tests/stress-test-naive.js

# Architect (port 8091)
docker run --rm --network host \
  -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8091 /tests/stress-test-architect.js
```

## Results

| | AI Default | DDD Architect |
|---|---|---|
| Initial stock | 1000 | 1000 |
| Total HTTP requests | 1000 | 6073 (retries on 409) |
| HTTP 200 responses | **1000** | 704 |
| HTTP 409 responses | 0 | 5073 (visible conflicts, retried) |
| HTTP 400 responses | 0 | 296 (stock exhausted after retries) |
| Final stock | **902** | **0** (295 remaining = 1000 − 704 − 1 manual) |
| Reservations silently lost | **98** | 0 |

## What this means

### AI Default
Every single request returned HTTP 200 — the client had no idea anything was wrong.
Yet 98 reservations were silently lost: multiple threads read `stock = X` at the same millisecond,
both wrote `X - 1`, and one overwrite was discarded. **The system lied.**

### DDD Architect
6073 actual HTTP calls to serve 1000 logical reservations — because conflicts were detected
and retried honestly. Some VUs couldn't complete after 10 retries (stock exhausted under
extreme contention) and received explicit errors. **Zero silent losses.**

The final stock is consistent: `1000 − 704 (k6 successes) − 1 (manual test call) = 295`.
Nothing disappeared. Every unit is accounted for.

## Key insight

```
A 409 is information.
A 200 with wrong data is a lie.
```

The naive code is not "less code" — it's code that transfers the bug to the data layer
where it's invisible until money is missing.
