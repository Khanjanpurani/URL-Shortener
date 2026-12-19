package org.urlshortener.services;


import ch.qos.logback.core.util.MD5Util;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.urlshortener.annotation.LogExecutionTiming;
import org.urlshortener.dtos.*;
import org.urlshortener.pojos.*;
import org.urlshortener.repository.UrlRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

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
    @LogExecutionTiming
    public String getEncodedUrlAndSaveUrl(UrlShortenerRequest urlShortenerRequest){
        String originalUrl = urlNormalizationService.normalizeUrl(urlShortenerRequest.getUrl());

        String urlHash = getHash(originalUrl);

        if(urlHash == null){
            throw new RuntimeException("URL hash can not be generated");
        }
        Url alreadyExisted= checkIfUrlAlreadyExists(urlHash);
        if(alreadyExisted != null){
            return "http://localhost:8080/r/" + alreadyExisted.getEncodedUrlId();
        }

        Url url = new Url(null, originalUrl,urlHash);
        urlRepository.save(url);
       // urlRepository.saveAndFlush(url);
        long id = url.getId();
        String encodedId = base62Operations.encode(id);
        url.setEncodedUrlId(encodedId);
//        url.setUrlHash(urlHash);
        //urlRepository.save(url); WILL BE HANDLED BY DIRTY CHECKING
        return "http://localhost:8080/r/" + encodedId;
    }

    //public String getDecodedUrl()
    @LogExecutionTiming
    //will aop will not work here as method is private still keeping it here from learning pov
    private String getHash(String url){
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(url.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception e) {
            //Add error log here url hash generation failed
        }
        return null;
    }

    @LogExecutionTiming
    //will aop will not work here as method is private still keeping it here from learning pov
    private Url checkIfUrlAlreadyExists(String urlHash){

        Optional<Url> alreadyExistsUrl = urlRepository.findUrlByUrlHash(urlHash);
        return alreadyExistsUrl.orElse(null);

    }
}
