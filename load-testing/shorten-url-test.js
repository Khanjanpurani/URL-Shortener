
import http from 'k6/http';
import { check } from 'k6';

// Select test using: -e TEST_TYPE=load
const TEST_TYPE = __ENV.TEST_TYPE || 'smoke';

const BASE_URL = 'http://localhost:8080';

const USERNAME = 'k6tester';
const PASSWORD = 'TestPass123!';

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

    const success = check(response, {
        'shorten API returns 200': (res) => res.status === 200,
        'response contains shortened URL': (res) =>
            res.body && res.body.length > 0,
    });

    if (!success) {
        console.error(
            `VU=${__VU} ITER=${__ITER} STATUS=${response.status} BODY=${response.body}`
        );
    }
}
