# k6 Load Testing Results

This document contains the console output from the k6 user setup, URL-shortening, and redirect tests.

## Test Execution Summary

| Test | Script | Test type |
|---|---|---|
| User registration | `setup-user.js` | Setup |
| URL shortening | `shorten-url-test.js` | Smoke |
| URL shortening | `shorten-url-test.js` | Load |
| URL shortening | `shorten-url-test.js` | Stress |
| URL shortening | `shorten-url-test.js` | Spike |
| Redirect | `redirect.js` | Smoke |
| Redirect | `redirect.js` | Load |
| Redirect | `redirect.js` | Stress |
| Redirect | `redirect.js` | Spike |

---

## User Setup

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run setup-user.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: setup-user.js
        output: -

     scenarios: (100.00%) 1 scenario, 1 max VUs, 10m30s max duration (incl. graceful stop):
              * default: 1 iterations for each of 1 VUs (maxDuration: 10m0s, gracefulStop: 30s)

INFO[0000] k6 test user registered successfully!         source=console


█ TOTAL RESULTS

    checks_total.......: 1       4.403763/s
    checks_succeeded...: 100.00% 1 out of 1
    checks_failed......: 0.00%   0 out of 1

    ✓ user registered successfully

    HTTP
    http_req_duration..............: avg=215.1ms  min=215.1ms  med=215.1ms  max=215.1ms  p(90)=215.1ms  p(95)=215.1ms
      { expected_response:true }...: avg=215.1ms  min=215.1ms  med=215.1ms  max=215.1ms  p(90)=215.1ms  p(95)=215.1ms
    http_req_failed................: 0.00% 0 out of 1
    http_reqs......................: 1     4.403763/s

    EXECUTION
    iteration_duration.............: avg=226.55ms min=226.55ms med=226.55ms max=226.55ms p(90)=226.55ms p(95)=226.55ms
    iterations.....................: 1     4.403763/s

    NETWORK
    data_received..................: 312 B 1.4 kB/s
    data_sent......................: 185 B 815 B/s




running (00m00.2s), 0/1 VUs, 1 complete and 0 interrupted iterations
default ✓ [======================================] 1 VUs  00m00.2s/10m0s  1/1 iters, 1 per VU

```

## Shorten URL — Smoke Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=smoke shorten-url-test.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: shorten-url-test.js
        output: -

     scenarios: (100.00%) 1 scenario, 10 max VUs, 40s max duration (incl. graceful stop):
              * shorten_test: 5.00 iterations/s for 10s (maxVUs: 5-10, gracefulStop: 30s)

INFO[0000] Login successful. Starting smoke test.        source=console
INFO[0000] Test Run ID: 1798279467094                    source=console


█ TOTAL RESULTS

    checks_total.......: 102     9.957005/s
    checks_succeeded...: 100.00% 102 out of 102
    checks_failed......: 0.00%   0 out of 102

    ✓ shorten API returns 200
    ✓ response contains shortened URL

    HTTP
    http_req_duration..............: avg=27.32ms min=13.33ms med=20.74ms max=208.99ms p(90)=29.37ms p(95)=41.33ms
      { expected_response:true }...: avg=27.32ms min=13.33ms med=20.74ms max=208.99ms p(90)=29.37ms p(95)=41.33ms
    http_req_failed................: 0.00% 0 out of 52
    http_reqs......................: 52    5.07612/s

    EXECUTION
    iteration_duration.............: avg=23.98ms min=13.33ms med=21.26ms max=151.91ms p(90)=28.83ms p(95)=35.18ms
    iterations.....................: 51    4.978502/s
    vus............................: 0     min=0       max=0
    vus_max........................: 5     min=5       max=5

    NETWORK
    data_received..................: 18 kB 1.7 kB/s
    data_sent......................: 18 kB 1.7 kB/s




running (10.2s), 00/05 VUs, 51 complete and 0 interrupted iterations
shorten_test ✓ [======================================] 00/05 VUs  10s  5.00 iters/s

```

## Shorten URL — Load Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=load shorten-url-test.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: shorten-url-test.js
        output: -

     scenarios: (100.00%) 1 scenario, 150 max VUs, 2m0s max duration (incl. graceful stop):
              * shorten_test: Up to 150.00 iterations/s for 1m30s over 3 stages (maxVUs: 50-150, gracefulStop: 30s)

INFO[0000] Login successful. Starting load test.         source=console
INFO[0000] Test Run ID: 1798279487183                    source=console


█ TOTAL RESULTS

    checks_total.......: 14248   158.176752/s
    checks_succeeded...: 100.00% 14248 out of 14248
    checks_failed......: 0.00%   0 out of 14248

    ✓ shorten API returns 200
    ✓ response contains shortened URL

    HTTP
    http_req_duration..............: avg=8.56ms min=509.8µs med=7.67ms max=69.19ms p(90)=11.76ms p(95)=16.76ms
      { expected_response:true }...: avg=8.56ms min=509.8µs med=7.67ms max=69.19ms p(90)=11.76ms p(95)=16.76ms
    http_req_failed................: 0.00%  0 out of 7125
    http_reqs......................: 7125   79.099478/s

    EXECUTION
    iteration_duration.............: avg=8.69ms min=510.4µs med=7.72ms max=47.84ms p(90)=11.81ms p(95)=17.04ms
    iterations.....................: 7124   79.088376/s
    vus............................: 1      min=0         max=2
    vus_max........................: 50     min=50        max=50

    NETWORK
    data_received..................: 2.4 MB 27 kB/s
    data_sent......................: 2.5 MB 28 kB/s




running (1m30.1s), 000/050 VUs, 7124 complete and 0 interrupted iterations
shorten_test ✓ [======================================] 000/050 VUs  1m30s  149.99 iters/s

```

## Shorten URL — Stress Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=stress shorten-url-test.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: shorten-url-test.js
        output: -

     scenarios: (100.00%) 1 scenario, 300 max VUs, 2m30s max duration (incl. graceful stop):
              * shorten_test: Up to 400.00 iterations/s for 2m0s over 4 stages (maxVUs: 100-300, gracefulStop: 30s)

INFO[0000] Login successful. Starting stress test.       source=console
INFO[0000] Test Run ID: 1798279649170                    source=console
WARN[0044] Insufficient VUs, reached 300 active VUs and cannot initialize more  executor=ramping-arrival-rate scenario=shorten_test


█ TOTAL RESULTS

    checks_total.......: 13942   108.36644/s
    checks_succeeded...: 100.00% 13942 out of 13942
    checks_failed......: 0.00%   0 out of 13942

    ✓ shorten API returns 200
    ✓ response contains shortened URL

    HTTP
    http_req_duration..............: avg=3.57s min=509.6µs med=2.4s max=13.4s p(90)=7.89s p(95)=8.08s
      { expected_response:true }...: avg=3.57s min=509.6µs med=2.4s max=13.4s p(90)=7.89s p(95)=8.08s
    http_req_failed................: 0.00%  0 out of 6972
    http_reqs......................: 6972   54.190993/s

    EXECUTION
    dropped_iterations.............: 17778  138.182368/s
    iteration_duration.............: avg=3.57s min=509.7µs med=2.4s max=13.4s p(90)=7.89s p(95)=8.08s
    iterations.....................: 6971   54.18322/s
    vus............................: 23     min=0         max=300
    vus_max........................: 300    min=100       max=300

    NETWORK
    data_received..................: 2.4 MB 19 kB/s
    data_sent......................: 2.4 MB 19 kB/s




running (2m08.7s), 000/300 VUs, 6971 complete and 0 interrupted iterations
shorten_test ✓ [======================================] 000/300 VUs  2m0s  400.00 iters/s

```

## Shorten URL — Spike Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=spike shorten-url-test.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: shorten-url-test.js
        output: -

     scenarios: (100.00%) 1 scenario, 300 max VUs, 1m30s max duration (incl. graceful stop):
              * shorten_test: Up to 500.00 iterations/s for 1m0s over 4 stages (maxVUs: 100-300, gracefulStop: 30s)

INFO[0000] Login successful. Starting spike test.        source=console
INFO[0000] Test Run ID: 1798279782112                    source=console
WARN[0023] Insufficient VUs, reached 300 active VUs and cannot initialize more  executor=ramping-arrival-rate scenario=shorten_test


█ TOTAL RESULTS

    checks_total.......: 5240    73.780504/s
    checks_succeeded...: 100.00% 5240 out of 5240
    checks_failed......: 0.00%   0 out of 5240

    ✓ shorten API returns 200
    ✓ response contains shortened URL

    HTTP
    http_req_duration..............: avg=4.99s min=9.25ms med=5.28s max=17.6s p(90)=10.29s p(95)=10.9s
      { expected_response:true }...: avg=4.99s min=9.25ms med=5.28s max=17.6s p(90)=10.29s p(95)=10.9s
    http_req_failed................: 0.00%  0 out of 2621
    http_reqs......................: 2621   36.904332/s

    EXECUTION
    dropped_iterations.............: 16129  227.100334/s
    iteration_duration.............: avg=4.99s min=9.25ms med=5.29s max=17.6s p(90)=10.29s p(95)=10.9s
    iterations.....................: 2620   36.890252/s
    vus............................: 5      min=1         max=300
    vus_max........................: 300    min=100       max=300

    NETWORK
    data_received..................: 894 kB 13 kB/s
    data_sent......................: 913 kB 13 kB/s




running (1m11.0s), 000/300 VUs, 2620 complete and 0 interrupted iterations
shorten_test ✓ [======================================] 000/300 VUs  1m0s  050.88 iters/s

E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>

```

## Redirect — Smoke Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=smoke redirect.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: redirect.js
        output: -

     scenarios: (100.00%) 1 scenario, 10 max VUs, 40s max duration (incl. graceful stop):
              * redirect_test: 5.00 iterations/s for 10s (maxVUs: 5-10, gracefulStop: 30s)

INFO[0005] Starting smoke redirect test. Run ID: 1798280686306, 200 codes created.  source=console


█ THRESHOLDS

    http_req_duration
    ✓ 'p(95)<200' p(95)=30.13ms

    http_req_failed
    ✓ 'rate<0.01' rate=0.00%


█ TOTAL RESULTS

    checks_total.......: 102     6.59567/s
    checks_succeeded...: 100.00% 102 out of 102
    checks_failed......: 0.00%   0 out of 102

    ✓ redirect returns 302
    ✓ has Location header

    HTTP
    http_req_duration..............: avg=24.25ms min=739.2µs med=25.28ms max=302.34ms p(90)=28.56ms p(95)=30.13ms
      { expected_response:true }...: avg=24.25ms min=739.2µs med=25.28ms max=302.34ms p(90)=28.56ms p(95)=30.13ms
    http_req_failed................: 0.00% 0 out of 252
    http_reqs......................: 252   16.295186/s

    EXECUTION
    iteration_duration.............: avg=13.67ms min=739.2µs med=4.25ms  max=303.39ms p(90)=11.35ms p(95)=12.18ms
    iterations.....................: 51    3.297835/s
    vus............................: 0     min=0        max=0
    vus_max........................: 5     min=5        max=5

    NETWORK
    data_received..................: 85 kB 5.5 kB/s
    data_sent......................: 72 kB 4.6 kB/s




running (15.5s), 00/05 VUs, 51 complete and 0 interrupted iterations
redirect_test ✓ [======================================] 00/05 VUs  10s  5.00 iters/s

```

## Redirect — Load Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=load redirect.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: redirect.js
        output: -

     scenarios: (100.00%) 1 scenario, 150 max VUs, 2m0s max duration (incl. graceful stop):
              * redirect_test: Up to 300.00 iterations/s for 1m30s over 3 stages (maxVUs: 50-150, gracefulStop: 30s)

INFO[0005] Starting load redirect test. Run ID: 1798280716565, 200 codes created.  source=console


█ THRESHOLDS

    http_req_duration
    ✓ 'p(95)<200' p(95)=5.85ms

    http_req_failed
    ✓ 'rate<0.01' rate=0.00%


█ TOTAL RESULTS

    checks_total.......: 28498   299.870121/s
    checks_succeeded...: 100.00% 28498 out of 28498
    checks_failed......: 0.00%   0 out of 28498

    ✓ redirect returns 302
    ✓ has Location header

    HTTP
    http_req_duration..............: avg=2.2ms  min=0s med=1.39ms max=63.8ms  p(90)=3.55ms p(95)=5.85ms
      { expected_response:true }...: avg=2.2ms  min=0s med=1.39ms max=63.8ms  p(90)=3.55ms p(95)=5.85ms
    http_req_failed................: 0.00%  0 out of 14450
    http_reqs......................: 14450  152.050082/s

    EXECUTION
    iteration_duration.............: avg=1.92ms min=0s med=1.4ms  max=28.39ms p(90)=3.22ms p(95)=5.19ms
    iterations.....................: 14249  149.935061/s
    vus............................: 1      min=0          max=1
    vus_max........................: 50     min=50         max=50

    NETWORK
    data_received..................: 4.5 MB 47 kB/s
    data_sent......................: 1.1 MB 12 kB/s




running (1m35.0s), 000/050 VUs, 14249 complete and 0 interrupted iterations
redirect_test ✓ [======================================] 000/050 VUs  1m30s  299.99 iters/s

```

## Redirect — Stress Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=stress redirect.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: redirect.js
        output: -

     scenarios: (100.00%) 1 scenario, 300 max VUs, 2m30s max duration (incl. graceful stop):
              * redirect_test: Up to 800.00 iterations/s for 2m0s over 4 stages (maxVUs: 100-300, gracefulStop: 30s)

INFO[0005] Starting stress redirect test. Run ID: 1798280817029, 200 codes created.  source=console


█ THRESHOLDS

    http_req_duration
    ✓ 'p(95)<200' p(95)=1.8ms

    http_req_failed
    ✓ 'rate<0.01' rate=0.00%


█ TOTAL RESULTS

    checks_total.......: 98996   792.128053/s
    checks_succeeded...: 100.00% 98996 out of 98996
    checks_failed......: 0.00%   0 out of 98996

    ✓ redirect returns 302
    ✓ has Location header

    HTTP
    http_req_duration..............: avg=1.16ms min=0s med=1.07ms max=63.92ms p(90)=1.54ms p(95)=1.8ms
      { expected_response:true }...: avg=1.16ms min=0s med=1.07ms max=63.92ms p(90)=1.54ms p(95)=1.8ms
    http_req_failed................: 0.00%  0 out of 49699
    http_reqs......................: 49699  397.672351/s

    EXECUTION
    iteration_duration.............: avg=1.11ms min=0s med=1.09ms max=16.92ms p(90)=1.56ms p(95)=1.82ms
    iterations.....................: 49498  396.064026/s
    vus............................: 1      min=0          max=4
    vus_max........................: 100    min=100        max=100

    NETWORK
    data_received..................: 16 MB  124 kB/s
    data_sent......................: 3.8 MB 30 kB/s




running (2m05.0s), 000/100 VUs, 49498 complete and 0 interrupted iterations
redirect_test ✓ [======================================] 000/100 VUs  2m0s  799.99 iters/s

```

## Redirect — Spike Test

```text
E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>k6 run -e TEST_TYPE=spike redirect.js

         /\      Grafana   /‾‾/
    /\  /  \     |\  __   /  /
/  \/    \    | |/ /  /   ‾‾\
/          \   |   (  |  (‾)  |
/ __________ \  |_|\_\  \_____/


     execution: local
        script: redirect.js
        output: -

     scenarios: (100.00%) 1 scenario, 300 max VUs, 1m30s max duration (incl. graceful stop):
              * redirect_test: Up to 800.00 iterations/s for 1m0s over 4 stages (maxVUs: 100-300, gracefulStop: 30s)

INFO[0005] Starting spike redirect test. Run ID: 1798280957922, 200 codes created.  source=console


█ THRESHOLDS

    http_req_duration
    ✓ 'p(95)<200' p(95)=2.28ms

    http_req_failed
    ✓ 'rate<0.01' rate=0.00%


█ TOTAL RESULTS

    checks_total.......: 58498   899.387002/s
    checks_succeeded...: 100.00% 58498 out of 58498
    checks_failed......: 0.00%   0 out of 58498

    ✓ redirect returns 302
    ✓ has Location header

    HTTP
    http_req_duration..............: avg=1.26ms min=0s med=1.04ms max=71.23ms p(90)=1.54ms p(95)=2.28ms
      { expected_response:true }...: avg=1.26ms min=0s med=1.04ms max=71.23ms p(90)=1.54ms p(95)=2.28ms
    http_req_failed................: 0.00%  0 out of 29450
    http_reqs......................: 29450  452.783808/s

    EXECUTION
    iteration_duration.............: avg=1.16ms min=0s med=1.05ms max=16.12ms p(90)=1.55ms p(95)=2.18ms
    iterations.....................: 29249  449.693501/s
    vus............................: 0      min=0          max=3
    vus_max........................: 100    min=100        max=100

    NETWORK
    data_received..................: 9.2 MB 141 kB/s
    data_sent......................: 2.3 MB 35 kB/s




running (1m05.0s), 000/100 VUs, 29249 complete and 0 interrupted iterations
redirect_test ✓ [======================================] 000/100 VUs  1m0s  051.46 iters/s

E:\khanjan pc\Projects\Spring-boot\Url-Shortener\Url-Shortener\load-testing>
```
```
