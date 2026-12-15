package org.urlshortener.services;

import org.springframework.stereotype.Service;
import org.urlshortener.exception.InvalidUrlException;

import java.net.URI;
import java.net.URISyntaxException;

@Service
public class UrlNormalizationService {

    public String normalizeUrl(String input) {

        if (input == null || input.isBlank()) {
            throw new InvalidUrlException("URL cannot be empty");
        }

        String url = input.trim();

        if (url.startsWith("//")) {
            throw new InvalidUrlException("Invalid URL");
        }

        // Add HTTPS when scheme is missing
        if (!url.contains("://")) {
            if (url.matches("(?i)^https?:.*")) {
                throw new InvalidUrlException("Invalid URL format");
            }

            url = "http://" + url;
        }

        try {
            URI uri = new URI(url);

            String scheme = uri.getScheme();

            if (!"http".equalsIgnoreCase(scheme) &&
                    !"https".equalsIgnoreCase(scheme)) {
                throw new InvalidUrlException(
                        "Only HTTP and HTTPS URLs are allowed");
            }

            if (!uri.isAbsolute() ||
                    uri.getHost() == null ||
                    uri.getHost().isBlank()) {
                throw new InvalidUrlException("Invalid URL");
            }

            if (uri.getUserInfo() != null) {
                throw new InvalidUrlException(
                        "URL credentials are not allowed");
            }

//            if (uri.getPort() > 65535) {
//                throw new IllegalArgumentException("Invalid port");
//            }

            return uri.toString();

        } catch (URISyntaxException e) {
            throw new InvalidUrlException("Invalid URL format");
        }
    }
}
