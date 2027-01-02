package org.urlshortener.services;


import ch.qos.logback.core.util.MD5Util;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.urlshortener.annotation.LogExecutionTiming;
import org.urlshortener.dtos.*;
import org.urlshortener.pojos.*;
import org.urlshortener.repository.UrlRepository;
import org.urlshortener.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class ShortenerService {

    private final Base62Service base62Operations;
    private final UrlRepository urlRepository;
    private final UrlNormalizationService urlNormalizationService;
    private final UserRepository userRepository;
    private final UrlCreationService urlCreationService;

    public ShortenerService(Base62Service base62Operations, UrlRepository urlRepository, UrlNormalizationService urlNormalizationService, UserRepository userRepository, UrlCreationService urlCreationService){
        this.base62Operations = base62Operations;
        this.urlRepository = urlRepository;
        this.urlNormalizationService = urlNormalizationService;
        this.userRepository  = userRepository;
        this.urlCreationService = urlCreationService;
    }

    //For converting the url into base62 encoded
    //TODO WHAT HAPPENS WHEN 2 REQUEST COME FROM SAME USER WITH SAME URL AT SAME TIME HANDLE THIS CASE
    @LogExecutionTiming
    public String getEncodedUrlAndSaveUrl(UrlShortenerRequest urlShortenerRequest) {

        User user = getAuthenticatedUser();
        String originalUrl = urlNormalizationService.normalizeUrl(urlShortenerRequest.getUrl());
        String urlHash = getHash(originalUrl);

        if (urlHash == null) {
            throw new RuntimeException("URL hash can not be generated");
        }

        Url alreadyExisted = urlRepository.findByUrlHashAndUserId(urlHash, user.getId()).orElse(null);

        if (alreadyExisted != null) {
            return "http://localhost:8080/r/" + alreadyExisted.getEncodedUrlId();
        }

        try {
            String encodedId = urlCreationService.createUrl(originalUrl, urlHash, user);
            return "http://localhost:8080/r/" + encodedId;
        } catch (DataIntegrityViolationException exception) {

            Url existingUrl = urlRepository.findByUrlHashAndUserId(urlHash, user.getId())
                    .orElseThrow(() -> exception);
            return "http://localhost:8080/r/" + existingUrl.getEncodedUrlId();
        }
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

    private User getAuthenticatedUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String accountId = authentication.getName();

        Integer userId = Integer.valueOf(accountId);

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}
