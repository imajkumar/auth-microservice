package com.bellpatra.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger Configuration
 * 
 * Configures the API documentation for the Chakra ERP Authentication Service
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Chakra ERP Authentication Service API")
                        .description("Authentication microservice with JWT tokens, PIN system, and OAuth2 support")
                        .version("1.0.0"));
    }
}
