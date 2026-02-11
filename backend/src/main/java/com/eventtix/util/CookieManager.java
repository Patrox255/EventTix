package com.eventtix.util;

import com.eventtix.services.user.JwtToken;
import jakarta.servlet.http.Cookie;

public class CookieManager {
    // Use null to generate an empty cookie, which will be used to clear the cookie on the client side
    public static Cookie createRefreshTokenCookie(JwtToken refreshToken, int maxAge, String refreshTokenCookieName) {
        var refreshTokenCookie = new Cookie(refreshTokenCookieName, refreshToken!=null?refreshToken.toString():"");
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath("/users/refresh-token");
        refreshTokenCookie.setMaxAge(maxAge);
        return refreshTokenCookie;
    }
}
