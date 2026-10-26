
package com.eventtix.generic;

import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Makes all generated OpenAPI schemas have all their properties required by default, unless explicitly marked as optional.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer requiredPropertiesCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null
                    || openApi.getComponents().getSchemas() == null) {
                return;
            }

            for (Schema<?> schema :
                    openApi.getComponents().getSchemas().values()) {

                Map<String, Schema> properties = schema.getProperties();

                if (properties == null || properties.isEmpty()) {
                    continue;
                }

                List<String> required = new ArrayList<>(
                        properties.keySet()
                );

                schema.setRequired(required);
            }
        };
    }
}
