package com.erp.placement_portal.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Academic ERP - Placement Portal API",
        version = "1.0",
        description = "REST APIs for Use Case Slice 8.5 (Placement Student Application) and Admin review"
    )
)
public class OpenApiConfig {
}

