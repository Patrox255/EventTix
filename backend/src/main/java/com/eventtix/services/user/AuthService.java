package com.eventtix.services.user;

import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.User;
import com.eventtix.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    public AuthUserDetails getAuthUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (AuthUserDetails)authentication.getPrincipal();
    }

    public User getCurrentUser() {
        return userRepository.findById(getAuthUserDetails().getId()).orElse(null);
    }
}
