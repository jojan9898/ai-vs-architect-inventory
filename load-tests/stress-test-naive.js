import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  vus: 1000,
  iterations: 1000,
};

export default function () {
  const res = http.post(`${BASE_URL}/products/1/reserve`);
  check(res, { 'status 200': (r) => r.status === 200 });
}

export function handleSummary(data) {
  const http200 = data.metrics['http_req_duration'] ? data.metrics['http_reqs'].values.count : 0;
  console.log('\n=== NAIVE RESULT ===');
  console.log(`Total requests: ${data.metrics['http_reqs'].values.count}`);
  console.log('Check /products/1 manually to see final stock — expected 0, actual will be higher.');
}
