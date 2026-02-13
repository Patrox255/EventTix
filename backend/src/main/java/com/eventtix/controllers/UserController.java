package com.eventtix.controllers;

import com.eventtix.dtos.ErrorDto;
import com.eventtix.dtos.user.LoginUserRequest;
import com.eventtix.dtos.user.RegisterUserRequest;
import com.eventtix.dtos.user.RegisterUserResponse;
import com.eventtix.dtos.user.UserDto;
import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.exceptions.user.InvalidRefreshTokenException;
import com.eventtix.exceptions.user.PasswordsNotMatchException;
import com.eventtix.exceptions.user.UserAlreadyExistsException;
import com.eventtix.mappers.UserMapper;
import com.eventtix.repositories.UserRepository;
import com.eventtix.services.user.AuthService;
import com.eventtix.services.user.JwtService;
import com.eventtix.services.user.JwtToken;
import com.eventtix.services.user.UserService;
import com.eventtix.util.CookieManager;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final CsrfTokenRepository csrfTokenRepository;

    @Value("${spring.jwt.refreshToken.expiration}")
    private int refreshTokenExpiration;
    @Value("${spring.jwt.refreshToken.cookie}")
    private String refreshTokenCookieName;

    public UserController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService, UserMapper userMapper, UserRepository userRepository, AuthService authService, CsrfTokenRepository csrfTokenRepository) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.authService = authService;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @PostMapping
    public RegisterUserResponse registerUser(
            @Valid @RequestBody RegisterUserRequest registerUserRequest,
            HttpServletResponse response,
            @RequestHeader("User-Agent") String userAgent
    ) {
        var result = userService.registerUser(registerUserRequest, userAgent);
        addRefreshTokenCookie(response, result.getRefreshToken());
        return new RegisterUserResponse(userMapper.toUserDto(result.getUser()), result.getAccessToken().toString());
    }

    @ExceptionHandler({PasswordsNotMatchException.class, UserAlreadyExistsException.class})
    public ResponseEntity<ErrorDto> handleRegistrationExceptions(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.getMessage()));
    }

    @PostMapping("/login")
    public String login(
            @Valid @RequestBody LoginUserRequest loginUserRequest,
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestHeader("User-Agent") String userAgent
    ) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginUserRequest.getUsername(), loginUserRequest.getPassword())
        );
        var authUserDetails = (AuthUserDetails) authentication.getPrincipal();

        var refreshToken = jwtService.generateAndSaveInDbRefreshToken(authUserDetails, userAgent);
        addRefreshTokenCookie(response, refreshToken);

        CsrfToken csrfToken = csrfTokenRepository.generateToken(request);
        csrfTokenRepository.saveToken(csrfToken, request, response);

        return jwtService.generateAccessToken(authUserDetails).toString();
    }

    private void addRefreshTokenCookie(HttpServletResponse response, JwtToken refreshToken) {
        Cookie refreshTokenCookie = CookieManager.createRefreshTokenCookie(refreshToken, refreshTokenExpiration, refreshTokenCookieName);

        response.addCookie(refreshTokenCookie);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorDto> handleUsernameNotFoundException(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorDto("User with provided username not found!"));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDto> handleBadCredentialsException(Exception ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorDto("Invalid password!"));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        return ResponseEntity.ok(userMapper.toUserDto(authService.getCurrentUser()));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<String> getNewAccessToken(
        @CookieValue(name = "${spring.jwt.refreshToken.cookie}", required = false) String refreshToken
    ) {
        try {
            userService.getNewAccessToken(refreshToken);
            return ResponseEntity.ok(userService.getNewAccessToken(refreshToken));
        } catch (Exception e) {
            if (!(e instanceof UsernameNotFoundException) && !(e instanceof InvalidRefreshTokenException))
                log.error("Unexpected error while refreshing access token: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/csrf-init")
    public ResponseEntity<Void> csrfInit() {
        return ResponseEntity.ok().build();
    }
}
