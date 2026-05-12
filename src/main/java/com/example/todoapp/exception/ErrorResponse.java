package com.example.todoapp.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardised error response body returned by the global exception handler.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Standard error response returned when an API call fails")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Short error label", example = "Not Found")
    private String error;

    @Schema(description = "Human-readable error message", example = "Todo not found with id: 42")
    private String message;

    @Schema(description = "Request path that triggered the error", example = "/api/todos/42")
    private String path;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Timestamp of the error", example = "2024-01-15T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Field-level validation errors (present only on 400 responses)")
    private List<FieldError> fieldErrors;

    /**
     * Represents a single field-level validation failure.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Details of a single field validation error")
    public static class FieldError {

        @Schema(description = "Name of the field that failed validation", example = "title")
        private String field;

        @Schema(description = "Rejected value", example = "")
        private Object rejectedValue;

        @Schema(description = "Validation failure message", example = "Title must not be blank")
        private String message;
    }
}
