// k6 스트레스 테스트 (Spike Test)
// 목적: 과부하 상황에서의 실패 패턴 및 회복 여부 확인

import http from 'k6/http';
import { check, fail } from 'k6';
import { config, endpoints, headers } from './common/config.js';
import { createProductPayload } from './common/payload.js';

// 테스트 옵션: 급격한 부하 증가
export const options = {
    scenarios: {
        spike_test: {
            executor: 'constant-arrival-rate',
            rate: 1000,           // 초당 1000 요청
            timeUnit: '1s',
            duration: '5m',
            preAllocatedVUs: 500, // 최대 500 VU 사용
            maxVUs: 1000,
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<2000'],  // 스트레스 테스트는 완화된 기준
        http_req_failed: ['rate<0.10'],     // 10%까지 허용
    },
};

const MIN_ID = 1;
const MAX_ID = 1000;

// 에러 카운터
let errorCount = 0;
let successCount = 0;

export default function () {
    const isRead = Math.random() < 0.7;  // 70% 읽기
    const params = { headers: headers };

    let res;

    if (isRead) {
        const id = Math.floor(Math.random() * (MAX_ID - MIN_ID + 1)) + MIN_ID;
        res = http.get(`${config.baseURL}${endpoints.product(id)}`, params);

        if (res.status === 200) {
            successCount++;
        } else {
            errorCount++;
        }
    } else {
        const payload = createProductPayload();
        res = http.post(`${config.baseURL}${endpoints.products}`, payload, params);

        if (res.status === 201) {
            successCount++;
        } else {
            errorCount++;
        }
    }

    // 에러 상세 체크
    check(res, {
        'request successful': (r) => r.status >= 200 && r.status < 400,
        'response time < 5s': (r) => r.timings.duration < 5000,
    });
}

export function handleSummary(data) {
    const total = successCount + errorCount;
    const errorRate = total > 0 ? (errorCount / total) * 100 : 0;

    return {
        stdout: textSummary(data, { indent: ' ', enableColors: true }),
        'stress-test-result.json': JSON.stringify(data),
    };
}

function textSummary(data, options) {
    const { metrics } = data;
    const lines = [];

    lines.push('\n===== Stress Test Summary =====');
    lines.push(`Total Requests: ${metrics.http_reqs.values.count}`);
    lines.push(`Target Rate: 1000 req/s`);
    lines.push(`Actual Rate: ${metrics.http_reqs.values.rate.toFixed(2)} req/s`);
    lines.push('');
    lines.push('Response Times:');
    lines.push(`  Avg: ${metrics.http_req_duration.values.avg.toFixed(2)}ms`);
    lines.push(`  P50: ${metrics.http_req_duration.values['p(50)'].toFixed(2)}ms`);
    lines.push(`  P95: ${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms`);
    lines.push(`  P99: ${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms`);
    lines.push(`  Max: ${metrics.http_req_duration.values.max.toFixed(2)}ms`);
    lines.push('');
    lines.push('Errors:');
    lines.push(`  Failed Requests: ${metrics.http_req_failed.values.passes.toFixed(0)}`);
    lines.push(`  Error Rate: ${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%`);
    lines.push('');
    lines.push('System Limits:');
    lines.push(`  Max VUs Used: ${metrics.vus.values.max.toFixed(0)}`);
    lines.push(`  VUs Available: ${metrics.vus.values.max?.toFixed(0) || 'N/A'}`);
    lines.push('================================\n');

    return lines.join('\n');
}
