package com.eventtix.generic;

import com.eventtix.user.auth.JwtToken;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

public class CookieManager {
    // Use null to generate an empty cookie, which will be used to clear the cookie on the client side
    public static ResponseCookie createRefreshTokenCookie(JwtToken refreshToken, int maxAge, String refreshTokenCookieName) {
        return ResponseCookie.from(refreshTokenCookieName, refreshToken != null ? refreshToken.toString() : "")
                .httpOnly(true)
                .secure(true)
                .path("/users/refresh-token")
                .maxAge(maxAge)
                .sameSite("Strict")
                .build();
    }

    public static void addCookie(HttpServletResponse response, ResponseCookie cookie) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
