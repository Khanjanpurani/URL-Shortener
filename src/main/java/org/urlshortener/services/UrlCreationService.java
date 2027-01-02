package org.urlshortener.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.urlshortener.dtos.Url;
import org.urlshortener.dtos.User;
import org.urlshortener.repository.UrlRepository;


@Service
public class UrlCreationService {

    private final UrlRepository urlRepository;
    private final Base62Service base62Operations;

    public UrlCreationService(UrlRepository urlRepository, Base62Service base62Operations) {
        this.urlRepository = urlRepository;
        this.base62Operations = base62Operations;
    }

    @Transactional
    public String createUrl(String originalUrl, String urlHash, User user) {

        Url url = new Url(null, originalUrl, urlHash);
        url.setUser(user);

        urlRepository.saveAndFlush(url);

        String encodedId = base62Operations.encode(url.getId());
        url.setEncodedUrlId(encodedId);

        return encodedId;
    }
}