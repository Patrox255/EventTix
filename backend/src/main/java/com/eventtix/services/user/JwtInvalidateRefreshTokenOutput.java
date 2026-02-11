package com.eventtix.services.user;

import com.eventtix.entities.user.RefreshToken;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.ToString;

@AllArgsConstructor
@Builder
@ToString
public class JwtInvalidateRefreshTokenOutput {
    private JwtToken refreshToken;
    private RefreshToken refreshTokenEntity;
    private boolean hasBeenInvalidated;
    private boolean isValid;
}
