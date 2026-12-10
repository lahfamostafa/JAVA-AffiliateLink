package com.affiliateLink.security.jwt;

import javax.crypto.SecretKey;

import com.affiliateLink.security.auth.service.ProfileUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.time.Instant;
import java.util.Date;

@Service 
public class JwtService {
    private final SecretKey secretKey;
    private final long expiration;


    public JwtService(
            @Value("${security.jwt.secret}") String secret, 
            @Value("${security.jwt.expiration}") long expiration) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiration = expiration;
    }
    
    public String generateToken(ProfileUserDetails userDetails){
        Instant now = Instant.now();
        Instant expirationDate = now.plusMillis(expiration);

        return Jwts.builder()
                .subject(userDetails.getEmail())
                .claim("id",userDetails.getId())
                .claim("role",userDetails.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expirationDate))
                .signWith(secretKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationInSeconds() {
        return expiration / 1000;
    }
    
}
