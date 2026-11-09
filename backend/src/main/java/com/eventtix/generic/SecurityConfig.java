package com.eventtix.generic;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.user.UserService;
import com.eventtix.user.auth.JwtAuthenticationFilter;
import com.eventtix.user.auth.RefreshTokenInvalidationLogoutHandler;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.parser.Cookie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {
    private static final String UNAUTHORIZED_MESSAGE = "You have to be logged in to access this resource";
    private static final String FORBIDDEN_MESSAGE = "You don't have permission to access this resource";

    private final UserService userService;
    private final List<HttpSecurityCustomizer> httpSecurityCustomizers;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.frontend.url}")
    private String frontendUrl;
    @Value("${spring.jwt.refreshToken.cookie}")
    private String refreshTokenCookieName;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter,
                   RefreshTokenInvalidationLogoutHandler refreshTokenInvalidationLogoutHandler, ObjectMapper objectMapper) {
        http
            .cors(c->c.configurationSource(corsConfigurationSource()))
            .sessionManagement(c-> {
                c.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
            })
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(c-> {
                c.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                httpSecurityCustomizers.forEach(customizer -> customizer.customize(c));
                c.anyRequest().authenticated();
            })
            .logout(logout -> logout
                    .logoutUrl("/users/refresh-token/logout")
                    .addLogoutHandler(refreshTokenInvalidationLogoutHandler)
                    .logoutSuccessHandler((request, response, authentication) -> {
                        var cookie = CookieManager.createRefreshTokenCookie(null, 0, refreshTokenCookieName);
                        CookieManager.addCookie(response, cookie);
                        response.setStatus(HttpStatus.OK.value());
                        response.getWriter().flush();
                    })
            )
            .exceptionHandling(c-> {
                c.authenticationEntryPoint((request, response, authException) -> {
                    generateAuthErrorResponse(objectMapper, response, HttpStatus.UNAUTHORIZED,
                            UNAUTHORIZED_MESSAGE);
                });
                c.accessDeniedHandler((req, res, ex) -> {
                    generateAuthErrorResponse(objectMapper, res, HttpStatus.FORBIDDEN,
                            FORBIDDEN_MESSAGE);
                });
            })
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void generateAuthErrorResponse(ObjectMapper objectMapper, HttpServletResponse response,
                                                  HttpStatus httpStatus, String errorDtoMessage) throws IOException {
        response.setStatus(httpStatus.value());
        response.setContentType("application/json");

        var errorDto = new ErrorDto(
                errorDtoMessage,
                new HashMap<>()
        );
        response.getWriter().write(objectMapper.writeValueAsString(errorDto));
        response.getWriter().flush();
    }


    @Bean
    public AuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider(userService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(frontendUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-XSRF-TOKEN"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}
