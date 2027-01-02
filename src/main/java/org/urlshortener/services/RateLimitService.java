
package org.urlshortener.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.urlshortener.exception.RateLimitExceededException;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private static final Logger log = LoggerFactory.getLogger(RateLimitService.class);

    private static final String RATE_LIMIT_PREFIX = "rate-limit:user:";

    private final StringRedisTemplate redisTemplate;
    private final int maxRequests;
    private final Duration window;

    public RateLimitService(StringRedisTemplate redisTemplate,
            @Value("${app.max-request:100}") int maxRequests,
            @Value("${app.rate-limit.window-seconds:60}") long windowSeconds) {
        this.redisTemplate = redisTemplate;
        this.maxRequests = maxRequests;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    public void checkRateLimit(String userId) {

        String key = RATE_LIMIT_PREFIX + userId;

        try {

            redisTemplate.opsForValue().setIfAbsent(key, "0", window);

            Long requestCount = redisTemplate.opsForValue().increment(key);

            if (requestCount == null) {
                throw new IllegalStateException("Redis returned a null request count.");
            }

            if (requestCount > maxRequests) {

                Long remainingMillis = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);

                long retryAfter = remainingMillis != null && remainingMillis > 0 ? (remainingMillis + 999) / 1000 : 1;

                throw new RateLimitExceededException("Rate limit exceeded. Maximum " + maxRequests + " requests per " + window.getSeconds() + " seconds.", retryAfter);
            }

        } catch (RateLimitExceededException e) {
            throw e;
        } catch (DataAccessException e) {
            log.warn("Redis unavailable while checking rate limit for user {}. " + "Allowing request.", userId, e);
        }
    }
}