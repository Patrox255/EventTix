package com.eventtix;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {
    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgres() {
        DockerImageName image = DockerImageName
                .parse("postgis/postgis")
                        .asCompatibleSubstituteFor("postgres");
        return new PostgreSQLContainer<>(image).withReuse(true);
    }
}
