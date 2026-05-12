package com.example.todoapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Global CORS configuration for the Todo REST API.
 *
 * <p>Allows cross-origin requests from any origin so that clients such as
 * Swagger UI, frontend SPAs, and API testing tools can reach the API without
 * being blocked by the browser's same-origin policy.
 *
 * <p>Note: {@code allowCredentials(false)} is required when using the wildcard
 * {@code allowedOrigins("*")} — browsers reject credentialed requests paired
 * with a wildcard origin per the CORS specification.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD")
                .allowedHeaders("*")
                .exposedHeaders("Authorization", "Content-Disposition")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
