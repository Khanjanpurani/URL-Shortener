package org.urlshortener.services;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.urlshortener.dtos.Url;
import org.urlshortener.exception.UrlNotFoundException;
import org.urlshortener.repository.UrlRepository;

import java.time.Duration;

@Service
public class RedisService {

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String CACHE_PREFIX = "url:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    public RedisService(UrlRepository urlRepository, StringRedisTemplate redisTemplate) {
        this.urlRepository = urlRepository;
        this.redisTemplate = redisTemplate;
    }

    public String getOriginalUrl(String encodedUrlId) {

        String cacheKey = CACHE_PREFIX + encodedUrlId;

        String cachedUrl = redisTemplate.opsForValue().get(cacheKey);

        if (cachedUrl != null) {
            return cachedUrl;
        }

        Url url = urlRepository.findUrlByEncodedUrlId(encodedUrlId).orElseThrow(UrlNotFoundException::new);

        String originalUrl = url.getUrl();

        redisTemplate.opsForValue().set(cacheKey, originalUrl, CACHE_TTL);

        return originalUrl;
    }
}