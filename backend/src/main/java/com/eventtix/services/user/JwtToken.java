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
    private final Claims claims;
    private final String token;
    private final SecretKey secretKey;
    private final Instant expirationDate;

    public JwtToken(AuthUserDetails authUserDetails, int expirationInMillis, SecretKey secretKey) {
        this.claims = Jwts.claims()
                .add("username", authUserDetails.getUsername())
                .add("email", authUserDetails.getEmail())
                .add("role", authUserDetails.getRole().name())
                .build();
        expirationDate = Instant.now().plusMillis(expirationInMillis);
        JwtBuilder jwtBuilder = Jwts.builder()
                .subject(authUserDetails.getId().toString())
                .claims(this.claims)
                .issuedAt(new Date())
                .expiration(Date.from(expirationDate))
                .signWith(secretKey);
        this.token = jwtBuilder.compact();
        this.secretKey = secretKey;
    }

    public JwtToken(String token, SecretKey secretKey) {
        this.token = token;
        this.secretKey = secretKey;
        this.claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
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

    public Long getUserId() {
        return Long.parseLong(claims.getSubject());
    }

    @Override
    public String toString() {
        return token;
    }
}
