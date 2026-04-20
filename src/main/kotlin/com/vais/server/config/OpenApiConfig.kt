package com.vais.server.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("VAIS API")
                .description(
                    """
                    REST API for VAIS Server.

                    ## Authentication
                    Use `POST /api/v1/auth/login` to obtain a JWT token, then click **Authorize**
                    and paste the token. All protected endpoints require `Bearer <token>` in the
                    `Authorization` header.
                    """.trimIndent()
                )
                .version("1.0.0")
        )
        .addSecurityItem(SecurityRequirement().addList("Bearer Authentication"))
        .components(
            Components().addSecuritySchemes(
                "Bearer Authentication",
                SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Paste your JWT token (without 'Bearer ' prefix)")
            )
        )
}
