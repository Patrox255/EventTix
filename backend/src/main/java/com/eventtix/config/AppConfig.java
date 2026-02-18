package com.eventtix.config;

import com.eventtix.services.GeometryService;
import com.eventtix.specifications.LocationSpec;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {
    @Value("${spring.geometry.srid}")
    private String srid;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public GeometryService geometryService() {
        return new GeometryService(new GeometryFactory(new PrecisionModel(), Integer.parseInt(srid)));
    }

    @Bean
    // Had to handle it such way because I need to inject geometryService inside for creating a specification related to measuring the distance
    // between given location and locations from the database
    public LocationSpec locationSpec() {
        return new LocationSpec(geometryService());
    }
}
