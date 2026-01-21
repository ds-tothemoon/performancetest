// k6 Write 성능 테스트
// 목적: 대량 데이터 삽입 시 처리량 및 지연 시간 측정

import http from 'k6/http';
import { check, sleep } from 'k6';
import { SharedArray } from 'k6/data';
import { config, endpoints, headers, defaultThresholds } from './common/config.js';
import { createProductPayload } from './common/payload.js';

// 테스트 옵션
export const options = {
    scenarios: {
        constant_load: {
            executor: 'constant-vus',
            vus: 100,
            duration: '5m',
            gracefulStop: '30s',
        },
    },
    thresholds: {
        ...defaultThresholds,
        http_reqs: ['count>1000'],  // 최소 1000건 이상 처리
    },
};

// 요청 카운터
let requestCounter = 0;

export default function () {
    const payload = createProductPayload();
    const params = {
        headers: headers,
        tags: { name: 'CreateProduct' },
    };

    const res = http.post(`${config.baseURL}${endpoints.products}`, payload, params);

    // 응답 검증
    check(res, {
        'status is 201': (r) => r.status === 201,
        'has id': (r) => r.status === 201 && r.json('id') !== undefined,
        'response time < 500ms': (r) => r.timings.duration < 500,
    });

    requestCounter++;

    // 1~100ms 랜덤 대기 (실제 사용자 패턴 시뮬레이션)
    sleep(Math.random() * 0.1);
}

// 테스트 종료 후 요약
export function handleSummary(data) {
    return {
        stdout: textSummary(data, { indent: ' ', enableColors: true }),
        'write-test-result.json': JSON.stringify(data),
    };
}

function textSummary(data, options) {
    const { metrics } = data;
    const lines = [];

    lines.push('\n===== Write Test Summary =====');
    lines.push(`Total Requests: ${metrics.http_reqs.values.count}`);
    lines.push(`Requests/sec: ${metrics.http_reqs.values.rate.toFixed(2)}`);
    lines.push(`Avg Response Time: ${metrics.http_req_duration.values.avg.toFixed(2)}ms`);
    lines.push(`P95 Response Time: ${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms`);
    lines.push(`P99 Response Time: ${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms`);
    lines.push(`Failed Requests: ${metrics.http_req_failed.values.passes.toFixed(0)}`);
    lines.push(`Error Rate: ${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%`);
    lines.push('===============================\n');

    return lines.join('\n');
}
