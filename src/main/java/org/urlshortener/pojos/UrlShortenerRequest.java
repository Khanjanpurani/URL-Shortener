package org.urlshortener.pojos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class UrlShortenerRequest {

    //@NonNull
    @NotBlank
    @Size(max = 2000)
    private String url;
    public UrlShortenerRequest() {
    }

    public UrlShortenerRequest(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return url;
    }
}
