package com.example.automation.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Automation Engineer API",
                version = "1.0.0",
                description = "Sample API illustrating DDD layers (domain, repository, service) with JPA/H2 and Swagger UI."
        )
)
@Configuration
public class OpenApiConfig {
}
