package com.eventtix.services.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtRefreshTokenValidationData {
    private JwtToken refreshToken;
    private boolean valid;
}
