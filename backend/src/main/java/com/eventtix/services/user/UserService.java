package com.eventtix.services.user;

import com.eventtix.dtos.user.RegisterUserRequest;
import com.eventtix.dtos.user.RegisterUserResult;
import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.Role;
import com.eventtix.entities.user.RoleEnum;
import com.eventtix.entities.user.User;
import com.eventtix.exceptions.user.InvalidRefreshTokenException;
import com.eventtix.exceptions.user.PasswordsNotMatchException;
import com.eventtix.exceptions.user.UserAlreadyExistsException;
import com.eventtix.mappers.UserMapper;
import com.eventtix.repositories.RoleRepository;
import com.eventtix.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoleRepository roleRepository;

    public static AuthUserDetails getAuthUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (AuthUserDetails)authentication.getPrincipal();
    }

    public User getCurrentUser() {
        return userRepository.findById(getAuthUserDetails().getId()).orElse(null);
    }

    @Transactional
    public RegisterUserResult registerUser(RegisterUserRequest registerUserRequest, String userAgent) {
        if (!registerUserRequest.getPassword().equals(registerUserRequest.getConfirmPassword())) {
            throw new PasswordsNotMatchException();
        }

        if (userRepository.existsByEmailOrUsername(registerUserRequest.getEmail(), registerUserRequest.getUsername())) {
            throw new UserAlreadyExistsException();
        }

        User user = userMapper.toEntity(registerUserRequest);
        Role role = roleRepository.findByName(RoleEnum.USER).orElseThrow(()-> new RuntimeException("Default Role Not Found"));
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(registerUserRequest.getPassword()));
        userRepository.save(user);

        var authUserDetails = userMapper.toAuthUserDetails(user);
        var refreshToken = jwtService.generateAndSaveInDbRefreshToken(authUserDetails, userAgent);
        var accessToken = jwtService.generateAccessToken(authUserDetails);

        return new RegisterUserResult(refreshToken, accessToken, user);
    }

    @Override
    public AuthUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findUserByUsername(username).orElseThrow(()-> new UsernameNotFoundException("User not found with username: " + username));
        return userMapper.toAuthUserDetails(user);
    }

    public String getNewAccessToken(String refreshToken) {
        var data = jwtService.parseAndValidateRefreshToken(refreshToken);
        if (!data.isValid())
            throw new InvalidRefreshTokenException();

        var userDetails = userMapper.toAuthUserDetails(userRepository.findById(data.getRefreshToken().getUserId()).orElseThrow());
        var accessToken = jwtService.generateAccessToken(userDetails);
        return accessToken.toString();
    }
}
