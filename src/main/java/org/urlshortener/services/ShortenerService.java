package org.urlshortener.services;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.urlshortener.dtos.*;
import org.urlshortener.pojos.*;
import org.urlshortener.repository.UrlRepository;

@Service
public class ShortenerService {

    private final Base62Service base62Operations;
    private final UrlRepository urlRepository;
    private final UrlNormalizationService urlNormalizationService;

    public ShortenerService(Base62Service base62Operations,UrlRepository urlRepository,UrlNormalizationService urlNormalizationService){
        this.base62Operations = base62Operations;
        this.urlRepository = urlRepository;
        this.urlNormalizationService = urlNormalizationService;

    }

    //For converting the url into base62 encoded
    @Transactional
    public String getEncodedUrlAndSaveUrl(UrlShortenerRequest urlShortenerRequest){
        String originalUrl = urlNormalizationService.normalizeUrl(urlShortenerRequest.getUrl());
        Url url = new Url(null, originalUrl);
        urlRepository.save(url);
       // urlRepository.saveAndFlush(url);
        long id = url.getId();
        String encodedId = base62Operations.encode(id);
        url.setEncodedUrlId(encodedId);
        //urlRepository.save(url); WILL BE HANDLED BY DIRTY CHECKING
        return "http://localhost:8080/r/" + encodedId;
    }


    //public String getDecodedUrl()

}
