
package org.urlshortener.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.urlshortener.dtos.Url;
import org.urlshortener.exception.UrlNotFoundException;
import org.urlshortener.repository.UrlRepository;

import java.time.Duration;

@Service
public class RedisService {

    private static final Logger log = LoggerFactory.getLogger(RedisService.class);

    private static final String CACHE_PREFIX = "url:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;

    public RedisService(UrlRepository urlRepository, StringRedisTemplate redisTemplate) {
        this.urlRepository = urlRepository;
        this.redisTemplate = redisTemplate;
    }

    public String getOriginalUrl(String encodedUrlId) {

        String cacheKey = CACHE_PREFIX + encodedUrlId;
        boolean redisAvailable = true;

        try {
            String cachedUrl = redisTemplate.opsForValue().get(cacheKey);

            if (cachedUrl != null) {
                log.debug("Cache hit for short ID: {}", encodedUrlId);
                return cachedUrl;
            }

            log.debug("Cache miss for short ID: {}", encodedUrlId);

        } catch (DataAccessException e) {
            redisAvailable = false;
            log.warn("Redis unavailable while fetching short ID {}. Falling back to MySQL.", encodedUrlId, e);
        }

        Url url = urlRepository.findUrlByEncodedUrlId(encodedUrlId).orElseThrow(UrlNotFoundException::new);

        String originalUrl = url.getUrl();

        if (redisAvailable) {
            try {
                redisTemplate.opsForValue().set(cacheKey, originalUrl, CACHE_TTL);

            } catch (DataAccessException e) {
                log.warn("Redis unavailable while caching short ID {}. Returning URL from MySQL.", encodedUrlId, e);
            }
        }

        return originalUrl;
    }
}