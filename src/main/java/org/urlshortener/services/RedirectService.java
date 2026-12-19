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

    private Logger _log = LoggerFactory.getLogger(RedirectService.class);

    private final UrlRepository urlRepository;

    public RedirectService(UrlRepository urlRepository){
        this.urlRepository  = urlRepository;
    }

    @LogExecutionTiming
    public String getOriginalUrl(String id) {
        _log.info("Received short ID: " + id);
        Url url = urlRepository.findUrlByEncodedUrlId(id).
                orElseThrow(UrlNotFoundException::new);
        return url.getUrl();

//        Url url = urlRepository.findByEncodedUrlId(encodedId)
//                .orElseThrow(() ->
//                        new RuntimeException("Short URL not found"));
//
//        return url.getUrl();
    }
}
