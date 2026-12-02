package com.seuprojeto.rodoviaria.config

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.info.Info
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.security.SecurityScheme
import org.springframework.context.annotation.Configuration

/**
 * Documentação da API (Swagger UI em /swagger-ui.html).
 * O botão "Authorize" aceita o token JWT devolvido no cadastro ou login.
 */
@Configuration
@OpenAPIDefinition(
    info = Info(
        title = "Rodoviária API",
        version = "1.0.0",
        description = "API REST para gestão de rodoviária: paradas, ônibus, horários, viagens e venda de passagens."
    ),
    security = [SecurityRequirement(name = "bearerAuth")]
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
class OpenApiConfig
