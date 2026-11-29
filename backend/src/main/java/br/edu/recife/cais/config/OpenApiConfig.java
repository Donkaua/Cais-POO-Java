package br.edu.recife.cais.config;

@org.springframework.context.annotation.Configuration
@io.swagger.v3.oas.annotations.security.SecurityScheme(name = "bearerAuth", type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
    @org.springframework.context.annotation.Bean
    public io.swagger.v3.oas.models.OpenAPI caisApi() {
        return new io.swagger.v3.oas.models.OpenAPI().addSecurityItem(
                new io.swagger.v3.oas.models.security.SecurityRequirement().addList("bearerAuth"));
    }
}
