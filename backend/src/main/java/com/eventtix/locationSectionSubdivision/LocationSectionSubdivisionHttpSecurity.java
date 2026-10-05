package com.eventtix.locationSectionSubdivision;

import com.eventtix.generic.HttpSecurityCustomizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class LocationSectionSubdivisionHttpSecurity implements HttpSecurityCustomizer {
    @Override
    public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                .requestMatchers(HttpMethod.GET, "/location-section-subdivisions/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/location-section-subdivisions").authenticated();
    }
}
