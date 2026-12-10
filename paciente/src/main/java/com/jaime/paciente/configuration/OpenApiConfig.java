package com.jaime.paciente.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port}")
    private String puerto;

    @Bean
    public OpenAPI openAPI() {

        Info info = new Info()
                .title("API de Pacientes")
                .version("1.0.0")
                .description("API para la gestión de pacientes");

        Server gateway = new Server();
        gateway.setUrl("http://localhost:8080/api/pacientes");
        gateway.setDescription("Servidor de API Gateway");

        Server local = new Server();
        local.setUrl("http://localhost:8084");
        local.setDescription("Servidor local");

        OpenAPI api = new OpenAPI();
        api.setInfo(info);
        api.setServers(List.of(gateway, local));

        return api;
    }
}