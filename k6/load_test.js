// k6 부하 증가 테스트 (Ramp-up)
// 목적: 시스템 임계점(Throughput Limit) 확인

import http from 'k6/http';
import { check, sleep } from 'k6';
import { config, endpoints, headers } from './common/payload.js';
import { createProductPayload } from './common/payload.js';

// 테스트 옵션: 단계적 부하 증가
export const options = {
    scenarios: {
        ramp_up_load: {
            executor: 'ramping-vus',
            startVUs: 10,
            stages: [
                { duration: '2m', target: 10 },   // 1단계: 10 VU
                { duration: '2m', target: 50 },   // 2단계: 50 VU
                { duration: '2m', target: 100 },  // 3단계: 100 VU
                { duration: '2m', target: 300 },  // 4단계: 300 VU
                { duration: '2m', target: 500 },  // 5단계: 500 VU
            ],
            gracefulRampDown: '30s',
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<1000'],  // 부하 증가 시 완화된 기준
        http_req_failed: ['rate<0.05'],      // 5%까지 허용
    },
};

// 테스트할 ID 범위
const MIN_ID = 1;
const MAX_ID = 1000;

// 읽기/쓰기 비율 (80% 읽기, 20% 쓰기)
const READ_RATIO = 0.8;

export default function () {
    const isRead = Math.random() < READ_RATIO;
    const params = {
        headers: headers,
    };

    if (isRead) {
        // 읽기 요청
        const id = Math.floor(Math.random() * (MAX_ID - MIN_ID + 1)) + MIN_ID;
        params.tags = { name: 'GetProduct' };
        const res = http.get(`${config.baseURL}${endpoints.product(id)}`, params);

        check(res, {
            'GET status is 200': (r) => r.status === 200,
        });
    } else {
        // 쓰기 요청
        const payload = createProductPayload();
        params.tags = { name: 'CreateProduct' };
        const res = http.post(`${config.baseURL}${endpoints.products}`, payload, params);

        check(res, {
            'POST status is 201': (r) => r.status === 201,
        });
    }

    sleep(Math.random() * 0.1);
}

export function handleSummary(data) {
    return {
        stdout: textSummary(data, { indent: ' ', enableColors: true }),
        'load-test-result.json': JSON.stringify(data),
        'load-test-result.html': htmlReport(data),
    };
}

function textSummary(data, options) {
    const { metrics } = data;
    const lines = [];

    lines.push('\n===== Load Test Summary (Ramp-up) =====');
    lines.push(`Total Requests: ${metrics.http_reqs.values.count}`);
    lines.push(`Avg Requests/sec: ${metrics.http_reqs.values.rate.toFixed(2)}`);
    lines.push(`Peak Requests/sec: ${metrics.http_reqs.values.rate_max?.toFixed(2) || 'N/A'}`);
    lines.push('');
    lines.push('Response Times:');
    lines.push(`  Avg: ${metrics.http_req_duration.values.avg.toFixed(2)}ms`);
    lines.push(`  P50: ${metrics.http_req_duration.values['p(50)'].toFixed(2)}ms`);
    lines.push(`  P95: ${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms`);
    lines.push(`  P99: ${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms`);
    lines.push('');
    lines.push('Errors:');
    lines.push(`  Failed Requests: ${metrics.http_req_failed.values.passes.toFixed(0)}`);
    lines.push(`  Error Rate: ${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%`);
    lines.push('=========================================\n');

    return lines.join('\n');
}

function htmlReport(data) {
    const { metrics } = data;
    return `
<!DOCTYPE html>
<html>
<head>
    <title>Load Test Report</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        h1 { color: #333; }
        table { border-collapse: collapse; width: 50%; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #4CAF50; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .metric { margin: 20px 0; }
    </style>
</head>
<body>
    <h1>Load Test Report</h1>
    <div class="metric">
        <h2>Summary</h2>
        <table>
            <tr><th>Metric</th><th>Value</th></tr>
            <tr><td>Total Requests</td><td>${metrics.http_reqs.values.count}</td></tr>
            <tr><td>Avg Requests/sec</td><td>${metrics.http_reqs.values.rate.toFixed(2)}</td></tr>
            <tr><td>Avg Response Time</td><td>${metrics.http_req_duration.values.avg.toFixed(2)}ms</td></tr>
            <tr><td>P95 Response Time</td><td>${metrics.http_req_duration.values['p(95)'].toFixed(2)}ms</td></tr>
            <tr><td>P99 Response Time</td><td>${metrics.http_req_duration.values['p(99)'].toFixed(2)}ms</td></tr>
            <tr><td>Error Rate</td><td>${(metrics.http_req_failed.values.rate * 100).toFixed(2)}%</td></tr>
        </table>
    </div>
</body>
</html>
    `;
}
