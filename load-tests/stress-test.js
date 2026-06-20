import http from 'k6/http';
import { check } from 'k6';

// 1500 concurrent reservations against a product with 1000 stock.
// The invariant: stock never goes negative (no oversell). Exactly 1000
// reservations may succeed; the rest must be rejected. A lost update under
// concurrency would let two requests read the same stock and both decrement,
// overselling (negative stock) or losing reservations.
//
// Endpoints differ per app, so PATH and PRODUCT_ID are passed via env.
const BASE_URL = __ENV.BASE_URL;
const PATH = __ENV.PATH_PREFIX;        // /products or /api/products
const PID = __ENV.PRODUCT_ID;

export const options = { vus: 200, iterations: 1500 };

export default function () {
  let res, attempts = 0;
  do {                                  // retry on 409 (concurrency conflict)
    res = http.post(`${BASE_URL}${PATH}/${PID}/reserve`);
    attempts++;
  } while (res.status === 409 && attempts < 20);
  check(res, { '200 or 400': (r) => r.status === 200 || r.status === 400 });
}

export function handleSummary(data) {
  const prod = http.get(`${BASE_URL}${PATH}/${PID}`).json();
  const stock = prod.stock ?? prod.stockQuantity ?? prod.availableStock ?? '?';
  console.log(`\nFinal stock (must be 0, never negative): ${stock}`);
  console.log(`Total requests (with 409 retries): ${data.metrics.http_reqs.values.count}`);
  return {};
}
