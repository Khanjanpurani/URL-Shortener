# k6 run 2027-01-01_20-02

## Shorten

| Test | k6 exit code |
|---|---|
| smoke | 0 |
| spike | 0 |

## Redirect (Redis cache)

| Test | keyspace_hits | keyspace_misses | hit ratio | k6 exit code |
|---|---|---|---|---|
| smoke | 10 | 42 | 19.2% | 0 |
| load | 14051 | 200 | 98.6% | 0 |
| stress | 49302 | 200 | 99.6% | 0 |
| spike | 29051 | 200 | 99.3% | 0 |

