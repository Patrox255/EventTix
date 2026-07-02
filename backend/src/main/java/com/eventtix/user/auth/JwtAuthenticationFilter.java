package com.eventtix.user.auth;

import com.eventtix.user.UserNotFoundException;
import com.eventtix.user.UserMapper;
import com.eventtix.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final AuthUserDetailsMapper authUserDetailsMapper;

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

        var authUserDetails = authUserDetailsMapper.toAuthUserDetails(accessToken);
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
