import http from 'k6/http';
import { check } from 'k6';
import { Rate } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');

// Test configuration for bulk operations
export const options = {
  scenarios: {
    bulk_write: {
      executor: 'constant-vus',
      vus: 10,                  // 10 concurrent users
      duration: '5m',           // Run for 5 minutes
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    'errors': ['rate<0.05'],
    'http_req_duration': ['p(95)<5000'],  // Bulk operations may take longer
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const BULK_SIZE = 100; // Number of products per bulk request

// Generate bulk product data
function generateBulkProductData(count) {
  const products = [];
  const timestamp = Date.now();

  for (let i = 0; i < count; i++) {
    const randomId = timestamp + i;
    products.push({
      name: `Bulk Product ${randomId}`,
      price: Math.floor(Math.random() * 100000) + 1000,
      description: `Bulk performance test product ${randomId} - Batch insert testing`,
    });
  }

  return products;
}

export default function () {
  const url = `${BASE_URL}/api/products/bulk`;
  const payload = JSON.stringify(generateBulkProductData(BULK_SIZE));

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(url, payload, params);

  check(res, {
    'status is 201': (r) => r.status === 201,
    'response time < 5000ms': (r) => r.timings.duration < 5000,
    'returns array': (r) => Array.isArray(r.json()),
    'array has correct length': (r) => r.json().length === BULK_SIZE,
  }) || errorRate.add(1);
}
