package com.smartbank.transaction.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class ServiceJwtService {

    @Value("${jwt.service-secret}")
    private String serviceSecret;

    @Value("${jwt.service-expiration}")
    private long expiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(serviceSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateServiceToken() {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .subject("transaction-service")
                .claim("role", "SERVICE")
                .issuedAt(new Date(currentTime))
                .expiration(new Date(currentTime + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }
}