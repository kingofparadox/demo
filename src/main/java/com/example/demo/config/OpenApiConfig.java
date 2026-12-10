package com.example.demo.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API E-Commerce / Gestión")
                        .version("1.0.0")
                        .description("Documentación de endpoints para usuarios, productos, boletas y pedidos")
                        .contact(new Contact().name("Backend Team")));
    }

    @Bean
    public GroupedOpenApi usuariosGroup() {
        return GroupedOpenApi.builder()
                .group("1. Usuarios y Roles")
                .pathsToMatch("/api/usuarios/**")
                .build();
    }

    @Bean
    public GroupedOpenApi productosGroup() {
        return GroupedOpenApi.builder()
                .group("2. Productos y Categorías")
                .pathsToMatch("/api/productos/**")
                .build();
    }

    @Bean
    public GroupedOpenApi boletasGroup() {
        return GroupedOpenApi.builder()
                .group("3. Boletas")
                .pathsToMatch("/api/boletas/**")
                .build();
    }

    @Bean
    public GroupedOpenApi pedidosGroup() {
        return GroupedOpenApi.builder()
                .group("4. Pedidos")
                .pathsToMatch("/api/pedidos/**")
                .build();
    }
}