import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE_URL || 'http://localhost:8090';
const ID = __ENV.PRODUCT_ID || 'a0000000-0000-0000-0000-000000000001';

export const options = {
  vus: 100,
  iterations: 100,
};

export default function () {
  let res;
  let attempts = 0;
  do {
    res = http.post(`${BASE}/products/${ID}/reserve`);
    if (res.status === 409) {
      sleep(0.005);
    }
  } while (res.status === 409 && ++attempts < 10);

  check(res, {
    'status is 200 or 400': (r) => r.status === 200 || r.status === 400,
    'no server error': (r) => r.status !== 500,
  });
}
