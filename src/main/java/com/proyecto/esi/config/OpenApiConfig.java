package com.proyecto.esi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI esiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ESI API")
                        .description("API REST para la gestión de categorías, propuestas, materiales y jornadas de ESI.")
                        .version("1.0.0"));
    }
}
