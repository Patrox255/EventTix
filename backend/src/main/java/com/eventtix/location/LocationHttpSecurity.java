package com.eventtix.location;

import com.eventtix.generic.HttpSecurityCustomizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class LocationHttpSecurity implements HttpSecurityCustomizer {
    @Override
    public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                .requestMatchers(HttpMethod.GET, "/locations/**", "/locations").permitAll()
                .requestMatchers(HttpMethod.GET, "/location-section-subdivisions/**").permitAll();
    }
}
