import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '10s', target: 50 },
        { duration: '20s', target: 50 },
        { duration: '5s', target: 0 },
    ],
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
    // GET all products
    const allRes = http.get(`${BASE_URL}/api/products`);
    check(allRes, {
        'GET /api/products status 200': (r) => r.status === 200,
    });

    // GET single product (random id 1-100)
    const id = Math.floor(Math.random() * 100) + 1;
    const singleRes = http.get(`${BASE_URL}/api/products/${id}`);
    check(singleRes, {
        'GET /api/products/{id} status 200': (r) => r.status === 200,
    });

    sleep(0.5);
}
