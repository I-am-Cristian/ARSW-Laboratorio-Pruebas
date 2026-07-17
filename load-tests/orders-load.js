import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [{ duration: '20s', target: 10 }, { duration: '30s', target: 30 }, { duration: '20s', target: 0 }],
  thresholds: { http_req_failed: ['rate<0.05'], http_req_duration: ['p(95)<800'], checks: ['rate>0.95'] },
};

export default function () {
  const response = http.post(`${__ENV.BASE_URL || 'http://localhost:8080'}/orders`,
    JSON.stringify({ customerId: `CUS-${__VU}`, total: 120000 }),
    { headers: { 'Content-Type': 'application/json' } });
  check(response, { 'pedido creado': r => r.status === 201, 'duración menor a 800 ms': r => r.timings.duration < 800 });
  sleep(1);
}
