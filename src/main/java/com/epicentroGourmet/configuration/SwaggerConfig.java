package com.epicentroGourmet.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("Epicentro Gourmet - API REST")
                        .version("1.0")
                        .description("Documentación de los endpoints Rest para el Hito 3 - Grupo 04")
                        .contact(new Contact()
                                .name("Grupo 04 - Orientación a Objetos 2")));
    }
}
