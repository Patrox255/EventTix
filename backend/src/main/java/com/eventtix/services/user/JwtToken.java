package com.eventtix.services.user;

import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.RoleEnum;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.util.Date;

public class JwtToken {
    private Claims claims;
    private Instant expirationDate;

    private final String token;
    private final SecretKey secretKey;

    public JwtToken(AuthUserDetails authUserDetails, int expirationInMillis, String secret) {
        this.claims = Jwts.claims()
                .add("sub", authUserDetails.getId().toString())
                .add("username", authUserDetails.getUsername())
                .add("email", authUserDetails.getEmail())
                .add("role", authUserDetails.getRole().name())
                .build();
        expirationDate = Instant.now().plusMillis(expirationInMillis);
        this.secretKey = generateSecretKey(secret);
        JwtBuilder jwtBuilder = Jwts.builder()
                .claims(this.claims)
                .issuedAt(new Date())
                .expiration(Date.from(expirationDate))
                .signWith(secretKey);
        this.token = jwtBuilder.compact();
    }

    private static SecretKey generateSecretKey(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public JwtToken(String token, String secret) {
            this.token = token;
            this.secretKey = generateSecretKey(secret);
        try {
            this.claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            this.expirationDate = this.claims.getExpiration().toInstant();
        } catch (Exception e) {
            this.claims = null;
            this.expirationDate = null;
        }
    }

    public String getUsername() {
        return claims.get("username", String.class);
    }

    public String getEmail() {
        return claims.get("email", String.class);
    }

    public RoleEnum getRole() {
        return RoleEnum.valueOf(claims.get("role", String.class));
    }

    public Integer getUserId() {
        return Integer.valueOf(claims.getSubject());
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    @Override
    public String toString() {
        return token;
    }

    public boolean isValidAndNotExpired() {
        if (claims == null || expirationDate == null) {
            return false;
        }
        return Instant.now().isBefore(expirationDate);
    }
}
