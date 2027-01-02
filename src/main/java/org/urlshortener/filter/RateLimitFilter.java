package org.urlshortener.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.urlshortener.exception.RateLimitExceededException;
import org.urlshortener.services.RateLimitService;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    public RateLimitFilter(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // Apply rate limit only to URL shortening endpoint
        if (!request.getMethod().equals("POST") || !request.getServletPath().equals("/s")) {
            filterChain.doFilter(request, response);
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        //WAS GETTING AUTHENTICATION NULL HERE IN CASE WHEN JWT TOKEN IS NOT SENT AS JWT FILTER RUNS FOR ALL REQs SO IN CASE REQUEST IS SENT WITHOUT JWT WE PASS IT TO NEXT FILTER SO HERE WE GET NULL SO PUT A CHECK HERE AND RETURN IT SO IT GETS REJECTED/RETURNED 403 BY AUTHORIZATION FILTER
        if (authentication == null || !authentication.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }


        String userId = authentication.getName();
        try {
            rateLimitService.checkRateLimit(userId);
        } catch (RateLimitExceededException ex) {

            long retryAfter = ex.getRetryAfterSeconds();

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");

            // Standard HTTP header
            response.setHeader("Retry-After", String.valueOf(retryAfter));

            response.getWriter().write("""
            {
                "error": "Rate limit exceeded",
                "message": "%s",
                "retryAfter": %d
            }
            """.formatted(ex.getMessage(), retryAfter));

            return;
        }

        filterChain.doFilter(request, response);
    }
}