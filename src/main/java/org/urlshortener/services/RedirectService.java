package org.urlshortener.services;

import org.springframework.stereotype.Service;
import org.urlshortener.dtos.Url;
import org.urlshortener.exception.UrlNotFoundException;
import org.urlshortener.repository.UrlRepository;

import java.util.Optional;

@Service
public class RedirectService {

    private final UrlRepository urlRepository;

    public RedirectService(UrlRepository urlRepository){
        this.urlRepository  = urlRepository;
    }

    public String getOriginalUrl(String id) {
        System.out.println("Received short ID: " + id);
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
