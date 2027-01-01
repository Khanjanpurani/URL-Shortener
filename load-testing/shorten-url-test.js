import http from 'k6/http';
import { check } from 'k6';
import { Trend, Counter } from 'k6/metrics';

// Select test using: -e TEST_TYPE=load
const TEST_TYPE = __ENV.TEST_TYPE || 'smoke';

const BASE_URL = 'http://localhost:8080';

const USERNAME = 'k6tester';
const PASSWORD = 'TestPass123!';

// Rate limiting metrics: split response times by outcome
const allowedDuration = new Trend('allowed_duration', true);   // 200 responses (reached the controller)
const rejectedDuration = new Trend('rejected_duration', true); // 429 responses (stopped by the rate limiter)
const rateLimited = new Counter('rate_limited');               // how many requests got 429

// 429 is an EXPECTED answer when the limiter is on: do not count it in http_req_failed
http.setResponseCallback(http.expectedStatuses(200, 429));

// Different workloads for each test
const testConfigurations = {

    smoke: {
        executor: 'constant-arrival-rate',
        rate: 5,
        timeUnit: '1s',
        duration: '10s',
        preAllocatedVUs: 5,
        maxVUs: 10,
    },

    load: {
        executor: 'ramping-arrival-rate',
        startRate: 25,
        timeUnit: '1s',
        stages: [
            { target: 50, duration: '30s' },
            { target: 100, duration: '30s' },
            { target: 150, duration: '30s' },
        ],
        preAllocatedVUs: 50,
        maxVUs: 150,
    },

    stress: {
        executor: 'ramping-arrival-rate',
        startRate: 50,
        timeUnit: '1s',
        stages: [
            { target: 100, duration: '30s' },
            { target: 200, duration: '30s' },
            { target: 300, duration: '30s' },
            { target: 400, duration: '30s' },
        ],
        preAllocatedVUs: 100,
        maxVUs: 300,
    },

    spike: {
        executor: 'ramping-arrival-rate',
        startRate: 50,
        timeUnit: '1s',
        stages: [
            { target: 50, duration: '20s' },
            { target: 500, duration: '5s' },
            { target: 500, duration: '30s' },
            { target: 50, duration: '5s' },
        ],
        preAllocatedVUs: 100,
        maxVUs: 300,
    },
};

if (!testConfigurations[TEST_TYPE]) {
    throw new Error(`Invalid TEST_TYPE: ${TEST_TYPE}`);
}

export const options = {
    scenarios: {
        shorten_test: testConfigurations[TEST_TYPE],
    },
};

export function setup() {

    const loginPayload = JSON.stringify({
        userName: USERNAME,
        password: PASSWORD,
    });

    const loginResponse = http.post(
        `${BASE_URL}/auth/login`,
        loginPayload,
        {
            headers: {
                'Content-Type': 'application/json',
            },
        }
    );

    if (loginResponse.status !== 200) {
        throw new Error(`Login failed: ${loginResponse.status}`);
    }

    const token = loginResponse.json('token');

    if (!token) {
        throw new Error('JWT token not found');
    }

    // Unique identifier for this entire test execution
    const runId = Date.now().toString();

    console.log(`Login successful. Starting ${TEST_TYPE} test.`);
    console.log(`Test Run ID: ${runId}`);

    return {
        token,
        runId,
    };
}

export default function (data) {

    const payload = JSON.stringify({
        url: `https://example.com/k6-test?runId=${data.runId}&vu=${__VU}&iteration=${__ITER}`,
    });

    const response = http.post(
        `${BASE_URL}/s`,
        payload,
        {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${data.token}`,
            },
        }
    );

    if (response.status === 200) {
        allowedDuration.add(response.timings.duration);
    } else if (response.status === 429) {
        rejectedDuration.add(response.timings.duration);
        rateLimited.add(1);
    }

    const success = check(response, {
        'status is 200 or 429': (res) => res.status === 200 || res.status === 429,
        '200 contains shortened URL': (res) =>
            res.status !== 200 || (res.body && res.body.length > 0),
        '429 has Retry-After >= 1': (res) =>
            res.status !== 429 || parseInt(res.headers['Retry-After'], 10) >= 1,
    });

    // Only log REAL errors (500, 401, 403, timeouts...), not rate-limited requests
    if (!success) {
        console.error(
            `VU=${__VU} ITER=${__ITER} STATUS=${response.status} BODY=${response.body}`
        );
    }
}
