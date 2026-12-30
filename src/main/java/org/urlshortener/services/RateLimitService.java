package org.urlshortener.services;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.urlshortener.exception.RateLimitExceededException;

import java.time.Duration;

@Service
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;

    private static final String RATE_LIMIT_PREFIX = "rate-limit:user:";
    private static final int MAX_REQUESTS = 100;
    private static final Duration WINDOW = Duration.ofSeconds(60);

    public RateLimitService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void checkRateLimit(String userId) {

        String key = RATE_LIMIT_PREFIX + userId;

        Long requestCount = redisTemplate.opsForValue().increment(key);

        if (requestCount == 1) {
            redisTemplate.expire(key, WINDOW);
        }

        if (requestCount > MAX_REQUESTS) {
            throw new RateLimitExceededException("Rate limit exceeded. Maximum 100 requests per minute.");
        }
    }
}