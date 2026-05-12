package com.example.todoapp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Simple liveness / health-check endpoint.
 *
 * <p>Returns {@code {"status":"UP"}} with HTTP 200 so that load balancers,
 * uptime monitors, and Swagger UI can verify the API is reachable before
 * making authenticated or state-mutating requests.
 */
@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "API liveness check")
public class HealthController {

    @Operation(
        summary = "Health check",
        description = "Returns HTTP 200 with {\"status\":\"UP\"} when the application is running."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Application is healthy",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(example = "{\"status\":\"UP\"}")
        )
    )
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
