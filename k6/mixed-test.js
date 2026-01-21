import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');
const readTrend = new Trend('read_duration');
const writeTrend = new Trend('write_duration');

// Test configuration for mixed workload
export const options = {
  scenarios: {
    mixed_load: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '1m', target: 20 },    // Ramp up to 20 users
        { duration: '3m', target: 50 },    // Ramp up to 50 users
        { duration: '5m', target: 100 },   // Peak at 100 users
        { duration: '3m', target: 50 },    // Scale down
        { duration: '1m', target: 0 },     // Ramp down
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    'errors': ['rate<0.05'],
    'http_req_duration': ['p(95)<1000'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Generate random product data
function generateProductData() {
  const randomId = Math.floor(Math.random() * 1000000);
  return {
    name: `Product ${randomId}`,
    price: Math.floor(Math.random() * 100000) + 1000,
    description: `Mixed test product ${randomId}`,
  };
}

// Generate random product ID for read
function getRandomProductId() {
  return Math.floor(Math.random() * 10000) + 1;
}

// Mixed workload: 80% read, 20% write
export default function () {
  const operation = Math.random();

  if (operation < 0.8) {
    // READ operation (80%)
    const productId = getRandomProductId();
    const url = `${BASE_URL}/api/products/${productId}`;

    const res = http.get(url, {
      headers: { 'Content-Type': 'application/json' },
    });

    const success = check(res, {
      'read status is 200': (r) => r.status === 200 || r.status === 404, // 404 acceptable for random IDs
      'read response time < 500ms': (r) => r.timings.duration < 500,
    });

    if (!success && res.status !== 404) {
      errorRate.add(1);
    }

    readTrend.add(res.timings.duration);
  } else {
    // WRITE operation (20%)
    const url = `${BASE_URL}/api/products`;
    const payload = JSON.stringify(generateProductData());

    const res = http.post(url, payload, {
      headers: { 'Content-Type': 'application/json' },
    });

    check(res, {
      'write status is 201': (r) => r.status === 201,
      'write response time < 1000ms': (r) => r.timings.duration < 1000,
    }) || errorRate.add(1);

    writeTrend.add(res.timings.duration);
  }

  sleep(Math.random() * 2 + 0.5); // Random sleep between 0.5s and 2.5s
}
