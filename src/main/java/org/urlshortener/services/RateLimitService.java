package org.urlshortener.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.urlshortener.exception.RateLimitExceededException;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;
    private final int maxRequests;
    private final Duration window;

    private static final String RATE_LIMIT_PREFIX = "rate-limit:user:";

    public RateLimitService(StringRedisTemplate redisTemplate,
            @Value("${app.max-request:100}") int maxRequests,
            @Value("${app.rate-limit.window-seconds:60}") long windowSeconds) {
        this.redisTemplate = redisTemplate;
        this.maxRequests = maxRequests;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    public void checkRateLimit(String userId) {

        String key = RATE_LIMIT_PREFIX + userId;

        Long requestCount = redisTemplate.opsForValue().increment(key);

        if (Long.valueOf(1).equals(requestCount)) {
            redisTemplate.expire(key, window);
        }

        if (requestCount == null || requestCount > maxRequests) {

            Long remainingSeconds = redisTemplate.getExpire(key, TimeUnit.SECONDS);

            long retryAfter = remainingSeconds != null && remainingSeconds > 0 ? remainingSeconds : 1;

            throw new RateLimitExceededException("Rate limit exceeded. Maximum " + maxRequests + " requests per " + window.getSeconds() + " seconds.", retryAfter);
        }
    }
}