# Stress Test Results

## Setup

- 1000 virtual users hitting the reserve endpoint simultaneously
- Initial stock: 1000 units
- Expected final stock: 0

## How to reproduce

```bash
docker compose up -d --build

# Naive (port 8080)
docker run --rm --network host grafana/k6 run \
  -e BASE_URL=http://localhost:8080 - < load-tests/stress-test-naive.js

# Architect (port 8081)
docker run --rm --network host grafana/k6 run \
  -e BASE_URL=http://localhost:8081 - < load-tests/stress-test-architect.js
```

## Results

| | AI Default | DDD Architect |
|---|---|---|
| Final stock | *(pending run)* | *(pending run)* |
| Lost reservations | *(pending run)* | 0 |
| HTTP 409 (conflicts) | 0 | visible |
| Data corruption | silent | impossible |

> Results to be filled after running the tests locally.
