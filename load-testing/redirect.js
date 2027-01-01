
import http from 'k6/http';
import { check, sleep } from 'k6';

// Select test using: -e TEST_TYPE=load   (smoke | load | stress | spike)
const TEST_TYPE = __ENV.TEST_TYPE || 'smoke';

const BASE_URL = 'http://localhost:8080';

const USERNAME = 'k6tester';
const PASSWORD = 'TestPass123!';

// How many short URLs to create in setup() and then redirect to at random
const URL_COUNT = 200;

// Redirect is a read (one SELECT), so the rates are higher than the shorten test.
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
        startRate: 50,
        timeUnit: '1s',
        stages: [
            { target: 100, duration: '30s' },
            { target: 200, duration: '30s' },
            { target: 300, duration: '30s' },
        ],
        preAllocatedVUs: 50,
        maxVUs: 150,
    },

    stress: {
        executor: 'ramping-arrival-rate',
        startRate: 100,
        timeUnit: '1s',
        stages: [
            { target: 200, duration: '30s' },
            { target: 400, duration: '30s' },
            { target: 600, duration: '30s' },
            { target: 800, duration: '30s' },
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
            { target: 800, duration: '5s' },
            { target: 800, duration: '30s' },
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
        redirect_test: testConfigurations[TEST_TYPE],
    },
    // Pass/fail rules (the test still runs to the end; the summary marks them ✓ / ✗)
    thresholds: {
        http_req_failed: ['rate<0.01'],          // less than 1% errors
        http_req_duration: ['p(95)<200'],        // 95% of requests under 200 ms
    },
    // setup() creates URL_COUNT URLs through POST /s, which is rate limited (default 100/min).
    // When it gets 429 it waits for Retry-After, so setup can take ~1-2 min. k6's default is 60s.
    setupTimeout: '5m',
};

// Runs ONCE: log in, create URL_COUNT short URLs, return their codes to all VUs
export function setup() {

    const loginResponse = http.post(
        `${BASE_URL}/auth/login`,
        JSON.stringify({ userName: USERNAME, password: PASSWORD }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    if (loginResponse.status !== 200) {
        throw new Error(`Login failed: ${loginResponse.status}`);
    }

    const token = loginResponse.json('token');
    if (!token) {
        throw new Error('JWT token not found');
    }

    // Unique per run, so these are new rows and not dedup hits from older runs
    const runId = Date.now().toString();
    const codes = [];

    for (let i = 0; i < URL_COUNT; i++) {
        const res = createShortUrl(token, `https://example.com/k6-redirect?runId=${runId}&n=${i}`);

        if (res.status !== 200) {
            throw new Error(`Creating short URL ${i} failed: ${res.status} ${res.body}`);
        }

        // Response: {"shortenedUrl":"http://localhost:8080/r/<code>"}
        const shortenedUrl = res.json('shortenedUrl');
        const code = shortenedUrl.split('/r/')[1];
        codes.push(code);
    }

    console.log(`Starting ${TEST_TYPE} redirect test. Run ID: ${runId}, ${codes.length} codes created.`);

    // Token is not returned: /r/** is public, so the redirect test sends no JWT
    return { codes };
}

// POST /s, and if the rate limiter says 429: wait Retry-After seconds and try again (max 5 times).
// This is what a well-behaved client does with the Retry-After header.
function createShortUrl(token, url) {
    for (let attempt = 1; ; attempt++) {
        const res = http.post(
            `${BASE_URL}/s`,
            JSON.stringify({ url }),
            {
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`,
                },
                tags: { name: 'setup POST /s' },   // keep setup requests apart from the redirect numbers
            }
        );

        if (res.status !== 429 || attempt === 5) {
            return res;
        }

        const waitSeconds = parseInt(res.headers['Retry-After'], 10) || 1;
        console.log(`Rate limited while creating URLs, waiting ${waitSeconds}s (Retry-After)`);
        sleep(waitSeconds);
    }
}

// One iteration = one redirect to a random code
export default function (data) {

    const code = data.codes[Math.floor(Math.random() * data.codes.length)];

    const response = http.get(`${BASE_URL}/r/${code}`, {
        // IMPORTANT: do not follow the 302, otherwise k6 would load example.com
        // and we would measure (and load) someone else's website
        redirects: 0,
        tags: { name: 'GET /r/{code}' },   // group all codes under one name in the results
    });

    const success = check(response, {
        'redirect returns 302': (res) => res.status === 302,
        'has Location header': (res) => !!res.headers['Location'],
    });

    if (!success) {
        console.error(`CODE=${code} STATUS=${response.status} BODY=${response.body}`);
    }
}