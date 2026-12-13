package org.urlshortener.pojos;

public class UrlShortenerResponse {

    private String shortenedUrl;

    public UrlShortenerResponse(String shortenedUrl) {
        this.shortenedUrl = shortenedUrl;
    }

    public UrlShortenerResponse() {
    }

    public String getShortenedUrl() {
        return shortenedUrl;
    }

    public void setShortenedUrl(String shortenedUrl) {
        this.shortenedUrl = shortenedUrl;
    }
}
