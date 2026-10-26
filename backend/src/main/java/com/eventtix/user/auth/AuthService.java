package com.eventtix.user.auth;

import com.eventtix.user.entities.User;
import com.eventtix.user.UserRepository;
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
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUserDetails)) {
            return null;
        }
        return (AuthUserDetails)authentication.getPrincipal();
    }

    public User getCurrentUser() {
        AuthUserDetails details = getAuthUserDetails();
        if (details == null) {
            return null;
        }
        return userRepository.findById(getAuthUserDetails().getId()).orElse(null);
    }

    public boolean isAuthenticated() {
        return getAuthUserDetails() != null;
    }
}
