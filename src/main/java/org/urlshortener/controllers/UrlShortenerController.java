package org.urlshortener.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.urlshortener.pojos.UrlShortenerRequest;
import org.urlshortener.pojos.UrlShortenerResponse;
import org.urlshortener.services.RedirectService;
import org.urlshortener.services.ShortenerService;

import java.net.URI;
import java.net.URISyntaxException;

@RestController
public class UrlShortenerController {

    private final ShortenerService shortenerService;
    private final RedirectService redirectService;

    //WHY CONSTRUCTOR INJECTION IS BETTER THAN SETTER AND FIELD INJECTIONS
    public UrlShortenerController(ShortenerService shortenerService,RedirectService redirectService){
        this.shortenerService = shortenerService;
        this.redirectService = redirectService;
    }


    //HAD TO REMOVE THE PATH VARIABLE AS URL CAN BREAK FROM / IN SPRING WHEN WE SEND IN REQUEST PARAM OR IN URL
    //TAKES A URL AS INPUT AND RETURNS SHORTENED URL
//    @GetMapping(value = "/getShortUrl/{url}")
//    public String getShortenedUrl(@PathVariable("url")String url){
//        return shortenerService.getEncodedUrlAndSaveUrl(new UrlShortenerRequest(url));
//    }

    //TODO ADD REDIS,JWT,EXCEPTION HANDLING,LOGGING USING ADVICE,RATE LIMIT,USER ISOLATION,ASYNC,ANALYTICS(HOW MANY CLICKS ETC),LOAD TEST
    //TODO CHECK IF THE URL IS ALREADY SHORTENED OR NOT & IF SHORTENED RETURN THAT ONLY
    @PostMapping(value = "/s")
    public ResponseEntity<UrlShortenerResponse> getShortenedUrl(@Valid @RequestBody UrlShortenerRequest urlShortenerRequest){
        String shortenedUrl = shortenerService.getEncodedUrlAndSaveUrl(urlShortenerRequest);
        return ResponseEntity.status(HttpStatus.OK).body(new UrlShortenerResponse(shortenedUrl));
    }


    //HERE WE WILL GET LOCALHOST://SHORTENED URL SO TAKE THAT AS PATH VARIABLE AND SEARCH IT IN REDIS AND IF NOT FOUND THEN IN MYSQL

    @GetMapping(value = "/r/{shortUrlId}")
    public ResponseEntity<?> getRedirectedUrl(@PathVariable String shortUrlId) throws Exception {
        String originalUrl = redirectService.getOriginalUrl(shortUrlId);
        return ResponseEntity.status(HttpStatus.FOUND).location(new URI(originalUrl)).build();
    }
}
