package com.example.todoapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Todo REST API Spring Boot application.
 *
 * <p>Once started, the following URLs are available:
 * <ul>
 *   <li>Swagger UI  – http://localhost:8080/swagger-ui.html</li>
 *   <li>OpenAPI JSON – http://localhost:8080/api-docs</li>
 *   <li>H2 Console  – http://localhost:8080/h2-console</li>
 * </ul>
 */
@SpringBootApplication
public class TodoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoApplication.class, args);
    }
}
