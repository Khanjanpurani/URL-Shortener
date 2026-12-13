package org.urlshortener.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.urlshortener.dtos.*;
import org.urlshortener.pojos.*;
import org.urlshortener.repository.UrlRepository;

@Service
public class ShortenerService {

    private final Base62Service base62Operations;
    private final UrlRepository urlRepository;

    public ShortenerService(Base62Service base62Operations,UrlRepository urlRepository){
        this.base62Operations = base62Operations;
        this.urlRepository = urlRepository;

    }

    //For converting the url into base62 encoded
    @Transactional
    public String getEncodedUrlAndSaveUrl(UrlShortenerRequest urlShortenerRequest){
        Url url = new Url(null, urlShortenerRequest.getUrl());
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
