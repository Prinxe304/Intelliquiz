package com.aiquizs.backend.service.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secretkey}")
    private String secret;

    public String generateToken(String email) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + 1000 * 60 * 60 * 24);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(generateKey())
                .compact();

    }

    public SecretKey generateKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String getEmailFromToken(String token) {
        return Jwts.parser().verifyWith(generateKey()).build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

}
