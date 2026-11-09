package com.eventtix.user;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.orderBillingDetails.dtos.CreateOrderBillingDetailsRequest;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsDto;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsListItemDto;
import com.eventtix.user.auth.AuthService;
import com.eventtix.user.auth.InvalidRefreshTokenException;
import com.eventtix.user.auth.JwtService;
import com.eventtix.user.auth.JwtToken;
import com.eventtix.user.dtos.*;
import com.eventtix.user.auth.AuthUserDetails;
import com.eventtix.generic.CookieManager;
import com.eventtix.user.exceptions.PasswordsNotMatchException;
import com.eventtix.user.exceptions.UserAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final AuthService authService;

    @Value("${spring.jwt.refreshToken.expiration}")
    private int refreshTokenExpiration;
    @Value("${spring.jwt.refreshToken.cookie}")
    private String refreshTokenCookieName;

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

        return jwtService.generateAccessToken(authUserDetails).toString();
    }

    private void addRefreshTokenCookie(HttpServletResponse response, JwtToken refreshToken) {
        var refreshTokenCookie = CookieManager.createRefreshTokenCookie(refreshToken, refreshTokenExpiration, refreshTokenCookieName);
        CookieManager.addCookie(response, refreshTokenCookie);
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

    @GetMapping("/me/billing-details")
    public ResponseEntity<PageableResponse<OrderBillingDetailsListItemDto>> getOrderBillingDetailsForCurrentUser(
            @ParameterObject Pageable pageable
            ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        var response = userService.getOrderBillingDetailsForUser(currentUserId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me/billing-details/{orderBillingDetailsId}")
    public ResponseEntity<OrderBillingDetailsDto> getOrderBillingDetailsByIdForCurrentUser(
            @PathVariable long orderBillingDetailsId
    ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        var res = userService.getOrderBillingDetailsForUserById(currentUserId, orderBillingDetailsId);
        return ResponseEntity.ok(res);
    }

    @PatchMapping("/me/billing-details/{orderBillingDetailsId}/default")
    public ResponseEntity<Void> updateDefaultOrderBillingDetailsForCurrentUser(
            @PathVariable long orderBillingDetailsId
    ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        userService.updateDefaultOrderBillingDetailsForUser(currentUserId, orderBillingDetailsId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/billing-details")
    public ResponseEntity<Void> createOrderBillingDetailsForCurrentUser(
            @Valid @RequestBody CreateOrderBillingDetailsRequest request
    ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        var res = userService.createOrderBillingDetailsForUser(currentUserId, request);
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(res.getId())
                .toUri();

        return ResponseEntity.created(location).build();
    }

    @DeleteMapping("/me/billing-details/{orderBillingDetailsId}")
    public ResponseEntity<Void> deleteOrderBillingDetailsForCurrentUser(
            @PathVariable long orderBillingDetailsId
    ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        userService.deleteOrderBillingDetailsForUser(currentUserId, orderBillingDetailsId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/billing-details/{orderBillingDetailsId}")
    public ResponseEntity<Void> updateOrderBillingDetailsForCurrentUser(
            @PathVariable long orderBillingDetailsId,
            @Valid @RequestBody CreateOrderBillingDetailsRequest request
    ) {
        var currentUserId = authService.getAuthUserDetails().getId();
        userService.updateOrderBillingDetailsForUser(currentUserId, orderBillingDetailsId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<String> getNewAccessToken(
        @CookieValue(name = "${spring.jwt.refreshToken.cookie}", required = false) String refreshToken
    ) {
        try {
            return ResponseEntity.ok(userService.getNewAccessToken(refreshToken));
        } catch (Exception e) {
            if (!(e instanceof UsernameNotFoundException) && !(e instanceof InvalidRefreshTokenException))
                log.error("Unexpected error while refreshing access token: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
