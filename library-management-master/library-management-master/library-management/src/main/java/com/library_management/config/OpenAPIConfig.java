package com.library_management.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Library Management System API",
                version = "1.0",
                description = "API для системы управления библиотекой"
        )
)

@Configuration
public class OpenAPIConfig {
}