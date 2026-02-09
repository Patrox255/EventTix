package com.eventtix.dtos.user;

import com.eventtix.validators.Password;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginUserRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @Password
    private String password;
}
