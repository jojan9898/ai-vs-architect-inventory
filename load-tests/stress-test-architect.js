import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8091';
const PRODUCT_ID = '00000000-0000-0000-0000-000000000001';

export const options = {
  vus: 1000,
  iterations: 1000,
};

export default function () {
  let res;
  let attempts = 0;

  do {
    res = http.post(`${BASE_URL}/productos/${PRODUCT_ID}/reservar`);
    attempts++;
    if (res.status === 409) sleep(0.01);
  } while (res.status === 409 && attempts < 10);

  check(res, { 'status 200': (r) => r.status === 200 });
}

export function handleSummary(data) {
  console.log('\n=== ARCHITECT RESULT ===');
  console.log(`Total requests: ${data.metrics['http_reqs'].values.count}`);
  console.log('409s are retried automatically — final stock should be exactly 0.');
}
