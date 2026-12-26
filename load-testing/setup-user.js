
import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = 'http://localhost:8080';

const USERNAME = 'k6tester';
const PASSWORD = 'TestPass123!';

export default function () {
    const payload = JSON.stringify({
        userName: USERNAME,
        password: PASSWORD,
    });

    const response = http.post(
        `${BASE_URL}/auth/register`,
        payload,
        {
            headers: {
                'Content-Type': 'application/json',
            },
        }
    );

    const success = check(response, {
        'user registered successfully': (res) => res.status === 201,
    });

    if (success) {
        console.log('k6 test user registered successfully!');
    } else {
        console.log(`Registration status: ${response.status}`);
        console.log(`Response: ${response.body}`);
        console.log('If the user already exists, proceed to the load test.');
    }
}
