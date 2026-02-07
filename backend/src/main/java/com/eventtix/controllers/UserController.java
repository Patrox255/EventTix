package com.eventtix.controllers;

import com.eventtix.dtos.ErrorDto;
import com.eventtix.dtos.user.LoginUserRequest;
import com.eventtix.dtos.user.RegisterUserRequest;
import com.eventtix.dtos.user.RegisterUserResponse;
import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.exceptions.user.PasswordsNotMatchException;
import com.eventtix.exceptions.user.UserAlreadyExistsException;
import com.eventtix.mappers.UserMapper;
import com.eventtix.services.user.JwtService;
import com.eventtix.services.user.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Value("${spring.jwt.refreshTokenExpiration}")
    private int refreshTokenExpiration;

    public UserController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService, UserMapper userMapper) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @PostMapping
    public RegisterUserResponse registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
        var user = userService.registerUser(registerUserRequest);
        return new RegisterUserResponse(userMapper.toUserDto(user), jwtService.generateAccessToken(userMapper.toAuthUserDetails(user)).toString());
    }

    @ExceptionHandler({PasswordsNotMatchException.class, UserAlreadyExistsException.class})
    public ResponseEntity<ErrorDto> handleRegistrationExceptions(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.getMessage()));
    }

    @PostMapping
    public String login(
            @Valid @RequestBody LoginUserRequest loginUserRequest,
            HttpServletResponse response
    ) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginUserRequest.getName(), loginUserRequest.getPassword())
        );
        var authUserDetails = (AuthUserDetails) authentication.getPrincipal();

        var refreshToken = jwtService.generateRefreshToken(authUserDetails);
        Cookie refreshTokenCookie = new Cookie("refreshToken", refreshToken.toString());
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath("/users/refresh-token");
        refreshTokenCookie.setMaxAge(refreshTokenExpiration);

        response.addCookie(refreshTokenCookie);
        return jwtService.generateAccessToken(authUserDetails).toString();
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorDto> handleUsernameNotFoundException(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorDto("User with provided username not found!"));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDto> handleBadCredentialsException(Exception ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorDto("Invalid password!"));
    }
}
