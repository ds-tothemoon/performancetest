// k6 Read 성능 테스트
// 목적: 조회 성능 및 캐시 효과 검증

import http from 'k6/http';
import { check, sleep } from 'k6';
import { config, endpoints, headers, defaultThresholds } from './common/config.js';

// 테스트 옵션
export const options = {
    scenarios: {
        // Hot Data 테스트 (Cache Hit 100% 목표)
        hot_data: {
            executor: 'constant-vus',
            vus: 100,
            duration: '5m',
            gracefulStop: '30s',
        },
    },
    thresholds: {
        ...defaultThresholds,
        http_req_duration: ['p(95)<200'],  // Cache Hit 시 더 빠름
        http_reqs: ['count>5000'],
    },
};

// 테스트에 사용할 ID 범위 (사전에 데이터가 있다고 가정)
const MIN_ID = 1;
const MAX_ID = 1000;

export default function () {
    // 랜덤 ID 선택 (Hot Data 시나리오: 반복 조회)
    const id = Math.floor(Math.random() * (MAX_ID - MIN_ID + 1)) + MIN_ID;

    const params = {
        headers: headers,
        tags: { name: 'GetProduct' },
    };

    const res = http.get(`${config.baseURL}${endpoints.product(id)}`, params);

    // 응답 검증
    check(res, {
        'status is 200': (r) => r.status === 200,
        'has product data': (r) => r.json('id') !== undefined,
        'response time < 200ms': (r) => r.timings.duration < 200,
        'cache hit suspected': (r) => r.timings.duration < 50,  // Redis Cache Hit 추정
    });

    // 짧은 대기 (실제 사용자 패턴)
    sleep(Math.random() * 0.05);
}

export function handleSummary(data) {
    return {
        stdout: textSummary(data, { indent: ' ', enableColors: true }),
        'read-test-result.json': JSON.stringify(data),
    };
}

function textSummary(data, options) {
    const { metrics } = data;
    const lines = [];

    lines.push('\n===== Read Test Summary =====');
    lines.push(`Total Requests: ${metrics.http_reqs.values.count}`);
    lines.push(`Requests/sec: ${metrics.http_reqs.values.rate.toFixed(2)}`);
    lines.push(`Avg Response Time: ${metrics.http_req_duration.values.avg.toFixed(2)}ms`);
    lines.push(`P50 Response Time: ${metrics.http_req_duration.values['p(50)'].toFixed(2)}ms`);
    lines.push(`P95 Response Time: ${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms`);
    lines.push(`P99 Response Time: ${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms`);
    lines.push(`Min Response Time: ${metrics.http_req_duration.values.min.toFixed(2)}ms`);
    lines.push(`Failed Requests: ${metrics.http_req_failed.values.passes.toFixed(0)}`);
    lines.push(`Error Rate: ${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%`);
    lines.push('==============================\n');

    return lines.join('\n');
}
