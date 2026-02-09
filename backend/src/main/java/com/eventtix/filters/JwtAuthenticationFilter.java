package com.eventtix.filters;

import com.eventtix.exceptions.user.UserNotFoundException;
import com.eventtix.mappers.UserMapper;
import com.eventtix.repositories.UserRepository;
import com.eventtix.services.user.JwtService;
import com.eventtix.services.user.JwtToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Value("${spring.jwt.secret}")
    private String secretKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        var accessTokenStr = authHeader.replace("Bearer ", "");
        JwtToken accessToken = new JwtToken(accessTokenStr, secretKey);
        if (!accessToken.isValidAndNotExpired()) {
            filterChain.doFilter(request, response);
            return;
        }

        var relatedUser = userRepository.findById(accessToken.getUserId()).orElseThrow(UserNotFoundException::new);
        var authUserDetails = userMapper.toAuthUserDetails(relatedUser);
        var authentication = new UsernamePasswordAuthenticationToken(
            authUserDetails,
            null,
            authUserDetails.getAuthorities()
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);

    }
}
