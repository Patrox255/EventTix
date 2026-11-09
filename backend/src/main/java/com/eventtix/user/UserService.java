package com.eventtix.user;

import com.eventtix.generic.dtos.PageableResponse;
import com.eventtix.orderBillingDetails.OrderBillingDetailsMapper;
import com.eventtix.orderBillingDetails.OrderBillingDetailsRepository;
import com.eventtix.orderBillingDetails.OrderBillingDetailsSpec;
import com.eventtix.orderBillingDetails.dtos.CreateOrderBillingDetailsRequest;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsDto;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsListItemDto;
import com.eventtix.user.auth.*;
import com.eventtix.user.dtos.*;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.user.entities.Role;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import com.eventtix.user.exceptions.CouldNotFindRelatedUserEntityUponAuthException;
import com.eventtix.orderBillingDetails.exceptions.OrderBillingDetailsNotFoundException;
import com.eventtix.user.exceptions.PasswordsNotMatchException;
import com.eventtix.user.exceptions.UserAlreadyExistsException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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
    private final OrderBillingDetailsMapper orderBillingDetailsMapper;
    private final OrderBillingDetailsRepository orderBillingDetailsRepository;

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

    public OrderBillingDetails createOrderBillingDetailsForUser(int userId, CreateOrderBillingDetailsRequest request) {
        var relatedUser = userRepository.findById(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var orderBillingDetails = orderBillingDetailsMapper.toEntity(request);
        relatedUser.addOrderBillingDetails(orderBillingDetails);
        if (request.getIsDefault()) {
            relatedUser.setDefaultOrderBillingDetails(orderBillingDetails);
        }
        userRepository.save(relatedUser);
        return orderBillingDetails;
    }

    public void updateDefaultOrderBillingDetailsForUser(int userId, long orderBillingDetailsId) {
        var relatedUser = userRepository.findUserByIdWithOrderBillingDetails(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var orderBillingDetails = relatedUser.getOrderBillingDetails().stream()
                .filter(obd -> obd.getId() == orderBillingDetailsId)
                .findFirst()
                .orElseThrow(() -> new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED));
        relatedUser.setDefaultOrderBillingDetails(orderBillingDetails);
        userRepository.save(relatedUser);
    }

    public void updateOrderBillingDetailsForUser(int userId, long orderBillingDetailsId, CreateOrderBillingDetailsRequest request) {
        var relatedUser = userRepository.findUserByIdWithOrderBillingDetails(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var orderBillingDetails = relatedUser.getOrderBillingDetails().stream()
                .filter(obd -> obd.getId() == orderBillingDetailsId)
                .findFirst()
                .orElseThrow(() -> new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED));
        orderBillingDetailsMapper.updateEntity(request, orderBillingDetails);
        if (request.getIsDefault()) {
            relatedUser.setDefaultOrderBillingDetails(orderBillingDetails);
        }
        userRepository.save(relatedUser);
    }

    public OrderBillingDetailsDto getOrderBillingDetailsForUserById(int userId, long orderBillingDetailsId) {
        var relatedUser = userRepository.findUserByIdWithOrderBillingDetails(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var defaultOrderBillingDetailsId = relatedUser.getDefaultOrderBillingDetails() != null ? relatedUser.getDefaultOrderBillingDetails().getId() : null;
        var relatedOrderBillingDetails = relatedUser.getOrderBillingDetails().stream()
                .filter(obd -> obd.getId() == orderBillingDetailsId)
                .findFirst()
                .orElseThrow(() -> new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED));
        var mapped = orderBillingDetailsMapper.toDto(relatedOrderBillingDetails);
        mapped.setIsDefault(defaultOrderBillingDetailsId != null && defaultOrderBillingDetailsId.equals(relatedOrderBillingDetails.getId()));
        return mapped;
    }

    public PageableResponse<OrderBillingDetailsListItemDto> getOrderBillingDetailsForUser(int userId, Pageable pageable) {
        var relatedUser = userRepository.findById(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var defaultOrderBillingDetailsId = relatedUser.getDefaultOrderBillingDetails() != null ? relatedUser.getDefaultOrderBillingDetails().getId() : null;
        var spec = OrderBillingDetailsSpec.hasUserId(userId);
        var page = orderBillingDetailsRepository.findAll(spec, pageable);
        return new PageableResponse<>(page.getTotalPages(), page.getTotalElements(),
                page.map(od -> {
                    var mapped = orderBillingDetailsMapper.toListItemDto(od);
                    mapped.setIsDefault(defaultOrderBillingDetailsId != null && defaultOrderBillingDetailsId.equals(od.getId()));
                    return mapped;
                }).toList());
    }

    public void deleteOrderBillingDetailsForUser(int userId, long orderBillingDetailsId) {
        var relatedUser = userRepository.findUserByIdWithOrderBillingDetails(userId).orElseThrow(CouldNotFindRelatedUserEntityUponAuthException::new);
        var orderBillingDetails = relatedUser.getOrderBillingDetails().stream()
                .filter(obd -> obd.getId() == orderBillingDetailsId)
                .findFirst()
                .orElseThrow(() -> new OrderBillingDetailsNotFoundException(OrderBillingDetailsNotFoundException.OrderBillingDetailsNotFoundExceptionType.OWNER_RELATED));
        relatedUser.removeOrderBillingDetails(orderBillingDetails);
        userRepository.save(relatedUser);
    }
}
