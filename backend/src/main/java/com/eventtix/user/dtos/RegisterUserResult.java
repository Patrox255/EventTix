package com.eventtix.user.dtos;

import com.eventtix.user.entities.User;
import com.eventtix.user.auth.JwtToken;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterUserResult {
    private JwtToken refreshToken;
    private JwtToken accessToken;
    private User user;
}
