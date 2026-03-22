package com.group5.movietheater.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Movie Theater API",
                version = "1.0"
        ),
        servers = {
                @io.swagger.v3.oas.annotations.servers.Server(url = "/", description = "Current Host"),
                @io.swagger.v3.oas.annotations.servers.Server(url = "https://anhcuong.space", description = "Production"),
                @io.swagger.v3.oas.annotations.servers.Server(url = "http://localhost:6868", description = "Local Dev"),
        }
)
@SecurityScheme(
        name = "api",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
