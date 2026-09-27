package com.eventtix.user.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class RefreshTokenInvalidationLogoutHandler implements LogoutHandler {
    private final JwtService jwtService;

    @Value("${spring.jwt.refreshToken.cookie}")
    private String refreshTokenCookieName;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, @Nullable Authentication authentication) {
        Arrays.stream(request.getCookies())
                .filter(cookie -> cookie.getName().equals(refreshTokenCookieName))
                .findFirst()
                .ifPresent(cookie -> {
                    String refreshToken = cookie.getValue();
                    System.out.println("Invalidating refresh token: " + refreshToken);
                    var invalidationRes = jwtService.invalidateRefreshToken(refreshToken);
                    System.out.println("Refresh token invalidation result: " + invalidationRes);
                });
    }
}
