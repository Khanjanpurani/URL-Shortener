package org.urlshortener.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.urlshortener.annotation.LogExecutionTiming;
import org.urlshortener.dtos.Url;
import org.urlshortener.exception.UrlNotFoundException;
import org.urlshortener.repository.UrlRepository;

import java.util.Optional;

@Service
public class RedirectService {

    private static final Logger log =
            LoggerFactory.getLogger(RedirectService.class);

    private final RedisService redisService;

    public RedirectService(RedisService redisService) {
        this.redisService = redisService;
    }

    @LogExecutionTiming
    public String getOriginalUrl(String encodedUrlId) {

        log.info("Received short ID: {}", encodedUrlId);

        return redisService.getOriginalUrl(encodedUrlId);
    }
//    @LogExecutionTiming
//    public String getOriginalUrl(String id) {
//        _log.info("Received short ID: " + id);
//        Url url = urlRepository.findUrlByEncodedUrlId(id).
//                orElseThrow(UrlNotFoundException::new);
//        return url.getUrl();
//
////        Url url = urlRepository.findByEncodedUrlId(encodedId)
////                .orElseThrow(() ->
////                        new RuntimeException("Short URL not found"));
////
////        return url.getUrl();
//    }
}
