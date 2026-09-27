package com.eventtix.user.dtos;

import com.eventtix.user.auth.Password;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginUserRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @Password
    @NotBlank(message = "Password is required")
    private String password;
}
