package com.eventtix.dtos.user;

import com.eventtix.entities.user.User;
import com.eventtix.services.user.JwtToken;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterUserResult {
    private JwtToken refreshToken;
    private JwtToken accessToken;
    private User user;
}
