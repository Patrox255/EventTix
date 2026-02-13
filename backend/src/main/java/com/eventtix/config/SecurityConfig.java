package com.eventtix.config;

import com.eventtix.dtos.ErrorDto;
import com.eventtix.filters.CsrfCookieFilter;
import com.eventtix.filters.JwtAuthenticationFilter;
import com.eventtix.services.user.RefreshTokenInvalidationLogoutHandler;
import com.eventtix.services.user.UserService;
import com.eventtix.util.CookieManager;
import jakarta.servlet.http.Cookie;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {
    private final UserService userService;
    private final List<HttpSecurityCustomizer> httpSecurityCustomizers;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.frontend.url}")
    private String frontendUrl;
    @Value("${spring.jwt.refreshToken.cookie}")
    private String refreshTokenCookieName;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter, CsrfCookieFilter csrfCookieFilter, RefreshTokenInvalidationLogoutHandler refreshTokenInvalidationLogoutHandler, ObjectMapper objectMapper) {
        http
            .cors(c->c.configurationSource(corsConfigurationSource()))
            .sessionManagement(c-> {
                c.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
            })
            .csrf(c-> {
                    c
                .csrfTokenRepository(csrfTokenRepository())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy());
            })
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
                        response.addCookie(cookie);
                        response.setStatus(HttpStatus.OK.value());
                        response.getWriter().flush();
                    })
            )
            .exceptionHandling(c-> {
                c.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
                c.accessDeniedHandler((req, res, ex) -> {
                    if (!(ex instanceof CsrfException))
                        res.setStatus(HttpStatus.FORBIDDEN.value());
                    else {
                        res.setStatus(HttpStatus.UNAUTHORIZED.value());
                        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        res.setCharacterEncoding("UTF-8");
                        ErrorDto errorDto = new ErrorDto("Invalid or missing CSRF token");
                        res.getWriter().write(objectMapper.writeValueAsString(errorDto));
                    }
                });
            })
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(csrfCookieFilter(), JwtAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new PersistentCookieCsrfTokenRepository();
    }

    @Bean
    public CsrfCookieFilter csrfCookieFilter() {
        return new CsrfCookieFilter();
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
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-XSRF-TOKEN"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}
