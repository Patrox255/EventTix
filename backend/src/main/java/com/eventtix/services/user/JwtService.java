package com.eventtix.services.user;

import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.RefreshToken;
import com.eventtix.repositories.RefreshTokenRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private final RefreshTokenRepository refreshTokenRepository;
    @Value("${spring.jwt.secret}")
    private String secretKey;

    @Value("${spring.jwt.accessTokenExpiration}")
    private int accessTokenExpiration;

    @Value("${spring.jwt.refreshTokenExpiration}")
    private int refreshTokenExpiration;

    public JwtService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public JwtToken generateAccessToken(AuthUserDetails authUserDetails) {
        return new JwtToken(authUserDetails, accessTokenExpiration * 1000, generateSecretKey());
    }

    private SecretKey generateSecretKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public JwtToken generateRefreshToken(AuthUserDetails authUserDetails) {
        return new JwtToken(authUserDetails, refreshTokenExpiration * 1000, generateSecretKey());
    }

    public void saveRefreshToken(JwtToken refreshToken) {
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                        .token(refreshToken.toString())
                .expiryDate(refreshToken.)
                                        .
        refreshTokenRepository.save()
    }
}
