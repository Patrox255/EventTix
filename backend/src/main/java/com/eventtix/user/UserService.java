package com.eventtix.user;

import com.eventtix.user.auth.*;
import com.eventtix.user.dtos.RegisterUserRequest;
import com.eventtix.user.dtos.RegisterUserResult;
import com.eventtix.user.entities.Role;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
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
        // userAgent is supposed to always be filled apart from the method being called within DbSeeder
        JwtToken refreshToken = null;
        if (!userAgent.isBlank()) {
            refreshToken = jwtService.generateAndSaveInDbRefreshToken(authUserDetails, userAgent);
        }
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

        var userDetails = userMapper.toAuthUserDetails(userRepository.findById(data.getRefreshToken().getUserId()).orElseThrow(()->new UsernameNotFoundException("User not found with username: " + data.getRefreshToken().getUsername())));
        var accessToken = jwtService.generateAccessToken(userDetails);
        return accessToken.toString();
    }
}
