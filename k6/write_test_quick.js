// k6 Write 성능 테스트 (Quick Version)
// 목적: 대량 데이터 삽입 시 처리량 및 지연 시간 측정

import http from 'k6/http';
import { check, sleep } from 'k6';
import { config, endpoints, headers } from './common/config.js';
import { createProductPayload } from './common/payload.js';

// 테스트 옵션 - Quick Version
export const options = {
    scenarios: {
        constant_load: {
            executor: 'constant-vus',
            vus: 10,
            duration: '30s',
            gracefulStop: '10s',
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<500', 'p(99)<1000'],
        http_req_failed: ['rate<0.01'],
    },
};

export default function () {
    const payload = createProductPayload();
    const params = {
        headers: headers,
        tags: { name: 'CreateProduct' },
    };

    const res = http.post(`${config.baseURL}${endpoints.products}`, payload, params);

    check(res, {
        'status is 201': (r) => r.status === 201,
        'has id': (r) => r.status === 201 && r.json('id') !== undefined,
        'response time < 500ms': (r) => r.timings.duration < 500,
    });

    sleep(Math.random() * 0.1);
}

export function handleSummary(data) {
    const { metrics } = data;
    const lines = [];

    lines.push('\n===== Write Test Summary (Quick) =====');
    lines.push(`Total Requests: ${metrics.http_reqs.values.count}`);
    lines.push(`Requests/sec: ${metrics.http_reqs.values.rate.toFixed(2)}`);
    lines.push(`Avg Response Time: ${metrics.http_req_duration.values.avg.toFixed(2)}ms`);
    lines.push(`P95: ${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms`);
    lines.push(`P99: ${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms`);
    lines.push(`Failed: ${metrics.http_req_failed.values.passes.toFixed(0)}`);
    lines.push(`Error Rate: ${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%`);
    lines.push('=======================================\n');

    console.log(lines.join('\n'));
}
