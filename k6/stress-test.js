import http from 'k6/http';
import { check } from 'k6';
import { Rate } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');

// Stress test configuration - pushes system to limits
export const options = {
  scenarios: {
    stress_test: {
      executor: 'ramping-arrival-rate',
      startRate: 10,
      timeUnit: '1s',
      preAllocatedVUs: 100,
      maxVUs: 500,
      stages: [
        { duration: '2m', target: 50 },    // 50 requests/sec
        { duration: '2m', target: 100 },   // 100 requests/sec
        { duration: '2m', target: 200 },   // 200 requests/sec
        { duration: '2m', target: 500 },   // 500 requests/sec (stress point)
        { duration: '1m', target: 1000 },  // 1000 requests/sec (breaking point)
        { duration: '2m', target: 100 },   // Recovery
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    'errors': ['rate<0.2'],                // Allow higher error rate for stress test
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

function getRandomProductId() {
  return Math.floor(Math.random() * 10000) + 1;
}

export default function () {
  const productId = getRandomProductId();
  const url = `${BASE_URL}/api/products/${productId}`;

  const res = http.get(url, {
    headers: { 'Content-Type': 'application/json' },
  });

  check(res, {
    'status is 200 or 404': (r) => r.status === 200 || r.status === 404,
  }) || errorRate.add(1);
}
