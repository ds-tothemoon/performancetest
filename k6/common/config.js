// k6 공통 설정

export const config = {
    baseURL: __ENV.BASE_URL || 'http://localhost:8080',
    timeout: '30s',
};

export const endpoints = {
    products: '/api/products',
    product: (id) => `/api/products/${id}`,
};

export const headers = {
    'Content-Type': 'application/json',
};

// 기본 Threshold 설정
export const defaultThresholds = {
    http_req_duration: ['p(95)<500', 'p(99)<1000'],
    http_req_failed: ['rate<0.01'],
};
