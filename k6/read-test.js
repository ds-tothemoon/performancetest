import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');

// Test configuration
export const options = {
  scenarios: {
    read_load: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 10 },   // Ramp up to 10 users
        { duration: '1m', target: 50 },     // Ramp up to 50 users
        { duration: '2m', target: 100 },    // Ramp up to 100 users
        { duration: '2m', target: 200 },    // Ramp up to 200 users
        { duration: '1m', target: 0 },      // Ramp down
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    'errors': ['rate<0.05'],               // Error rate must be below 5%
    'http_req_duration': ['p(95)<500'],   // 95% of requests must complete below 500ms
    'http_req_duration': ['p(99)<1000'],  // 99% of requests must complete below 1s
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Generate random product ID (assuming products exist from 1 to 10000)
function getRandomProductId() {
  return Math.floor(Math.random() * 10000) + 1;
}

export default function () {
  const productId = getRandomProductId();
  const url = `${BASE_URL}/api/products/${productId}`;

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.get(url, params);

  check(res, {
    'status is 200': (r) => r.status === 200,
    'response time < 500ms': (r) => r.timings.duration < 500,
    'has product data': (r) => r.json('id') !== undefined,
  }) || errorRate.add(1);

  sleep(1); // 1 request per second per VU
}
