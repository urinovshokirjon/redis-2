import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '10s', target: 30 },
        { duration: '20s', target: 30 },
        { duration: '5s', target: 0 },
    ],
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
    const payload = JSON.stringify({
        name: `k6-product-${Date.now()}`,
        price: (Math.random() * 500).toFixed(2),
        description: 'created by k6 load test',
    });

    const params = { headers: { 'Content-Type': 'application/json' } };

    const res = http.post(`${BASE_URL}/api/products`, payload, params);
    check(res, {
        'POST /api/products status 201': (r) => r.status === 201,
    });

    sleep(0.3);
}
