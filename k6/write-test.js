import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');

// Test configuration
export const options = {
  scenarios: {
    write_load: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 5 },    // Ramp up to 5 users
        { duration: '1m', target: 20 },     // Ramp up to 20 users
        { duration: '2m', target: 50 },     // Ramp up to 50 users
        { duration: '1m', target: 0 },      // Ramp down
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    'errors': ['rate<0.05'],               // Error rate must be below 5%
    'http_req_duration': ['p(95)<1000'],  // 95% of requests must complete below 1s
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Generate random product data
function generateProductData() {
  const randomId = Math.floor(Math.random() * 1000000);
  return {
    name: `Product ${randomId}`,
    price: Math.floor(Math.random() * 100000) + 1000,
    description: `Performance test product ${randomId} - Description for testing write performance`,
  };
}

export default function () {
  const url = `${BASE_URL}/api/products`;
  const payload = JSON.stringify(generateProductData());

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(url, payload, params);

  check(res, {
    'status is 201': (r) => r.status === 201,
    'response time < 1000ms': (r) => r.timings.duration < 1000,
    'has product id': (r) => r.json('id') !== undefined,
  }) || errorRate.add(1);

  sleep(1); // 1 request per second per VU
}
