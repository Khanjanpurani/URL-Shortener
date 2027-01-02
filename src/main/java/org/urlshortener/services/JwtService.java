
package org.urlshortener.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private static final long EXPIRATION_MILLIS = 15 * 60 * 1000L;

    private final SecretKey secretKey;
    private final JwtParser jwtParser;

    public JwtService(@Value("${jwt.secret}") String secret) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);

        this.jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .build();
    }

    public String generateToken(String accountId) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(accountId)
                .issuedAt(new Date(now))
                .expiration(new Date(now + EXPIRATION_MILLIS))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractAccountId(String token) {

        Claims claims = jwtParser
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }
}
