package org.urlshortener.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.urlshortener.pojos.UrlShortenerRequest;
import org.urlshortener.services.ShortenerService;

@RestController
public class UrlShortenerController {

    private final ShortenerService shortenerService;

    //WHY CONSTRUCTOR INJECTION IS BETTER THAN SETTER AND FIELD INJECTIONS
    public UrlShortenerController(ShortenerService shortenerService){
        this.shortenerService = shortenerService;
    }


    //TAKES A URL AS INPUT AND RETURNS SHORTENED URL
    @GetMapping(value = "/getShortUrl/{url}")
    public String getShortenedUrl(@PathVariable("url")String url){
        return shortenerService.getEncodedUrlAndSaveUrl(new UrlShortenerRequest(url));
    }
}
