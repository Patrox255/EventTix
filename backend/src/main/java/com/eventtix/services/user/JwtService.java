package com.eventtix.services.user;

import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.RefreshToken;
import com.eventtix.exceptions.user.UserNotFoundException;
import com.eventtix.repositories.RefreshTokenRepository;
import com.eventtix.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    @Value("${spring.jwt.secret}")
    private String secretKey;

    @Value("${spring.jwt.accessToken.expiration}")
    private int accessTokenExpiration;

    @Value("${spring.jwt.refreshToken.expiration}")
    private int refreshTokenExpiration;

    public JwtService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    public JwtToken generateAccessToken(AuthUserDetails authUserDetails) {
        return new JwtToken(authUserDetails, accessTokenExpiration * 1000, secretKey);
    }

    @Transactional
    public JwtToken generateAndSaveInDbRefreshToken(AuthUserDetails authUserDetails, String userAgent) {
        var token = new JwtToken(authUserDetails, refreshTokenExpiration * 1000, secretKey);
        refreshTokenRepository.updateRevokedByUserIdAndUserAgent(true, authUserDetails.getId(), userAgent);

        saveRefreshToken(token,  userAgent);
        return token;
    }

    public void saveRefreshToken(JwtToken refreshToken, String userAgent) {
        // This exception should never be thrown, because the user should be authenticated before generating a refresh token, which
        // means that the user should exist in the database. The other case is when the user has just been registered also
        // makes sure that the user is saved in the database before generating a refresh token.
        var user = userRepository.findById(refreshToken.getUserId()).orElseThrow(UserNotFoundException::new);
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken.toString())
                .expiryDate(refreshToken.getExpirationDate())
                .userAgent(userAgent)
                .user(user)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);
    }

    public JwtRefreshTokenValidationData parseAndValidateRefreshToken(String refreshTokenStr) {
        var refreshToken = new JwtToken(refreshTokenStr, secretKey);
        if (!refreshToken.isValidAndNotExpired() || !refreshTokenRepository.existsValidRefreshToken(refreshTokenStr)) {
            return new JwtRefreshTokenValidationData(refreshToken, false);
        }

        return new JwtRefreshTokenValidationData(refreshToken, true);
    }

    public RefreshToken tryGetValidRefreshTokenEntity(String refreshTokenStr) {
        return refreshTokenRepository.getValidRefreshTokenByString(refreshTokenStr).orElse(null);
    }

    @Transactional
    public JwtInvalidateRefreshTokenOutput invalidateRefreshToken(String refreshTokenStr) {
        var refreshTokenEntity = tryGetValidRefreshTokenEntity(refreshTokenStr);
        var refreshTokenObj = new JwtToken(refreshTokenStr, secretKey);
        if  (refreshTokenEntity == null)
            return JwtInvalidateRefreshTokenOutput.builder()
                    .isValid(false)
                    .refreshTokenEntity(null)
                    .refreshToken(refreshTokenObj)
                    .hasBeenInvalidated(false)
                    .build();


        refreshTokenEntity.setRevoked(true);
        refreshTokenRepository.save(refreshTokenEntity);
        return JwtInvalidateRefreshTokenOutput.builder()
                .isValid(true)
                .refreshToken(refreshTokenObj)
                .refreshTokenEntity(refreshTokenEntity)
                .hasBeenInvalidated(true)
                .build();


    }
}
