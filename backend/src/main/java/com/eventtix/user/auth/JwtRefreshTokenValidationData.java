package com.eventtix.user.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtRefreshTokenValidationData {
    private JwtToken refreshToken;
    private boolean valid;
}
