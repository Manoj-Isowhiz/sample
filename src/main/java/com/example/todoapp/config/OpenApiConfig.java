package com.example.todoapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger configuration.
 *
 * <p>Swagger UI is available at: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI todoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Todo REST API")
                        .description(
                                "A fully functional To-Do List REST API built with Spring Boot. " +
                                "Use the endpoints below to create, read, update, delete, and " +
                                "complete todo items. All data is stored in an H2 in-memory " +
                                "database and resets on each application restart.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Todo API Support")
                                .email("support@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("https://sample-production-b996.up.railway.app")
                                .description("Production server"),
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server")));
    }
}
