package com.example.todoapp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO returned to the client for every {@code Todo} response.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Representation of a todo item returned by the API")
public class TodoResponseDTO {

    @Schema(description = "Unique identifier of the todo", example = "1")
    private Long id;

    @Schema(description = "Short title of the todo item", example = "Buy groceries")
    private String title;

    @Schema(description = "Optional detailed description", example = "Milk, eggs, bread, and coffee")
    private String description;

    @Schema(description = "Whether the todo has been completed", example = "false")
    private boolean completed;

    @Schema(description = "Timestamp when the todo was created", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp of the last update", example = "2024-01-15T11:00:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Timestamp when the todo was marked complete (null if not completed)", example = "null")
    private LocalDateTime completedAt;
}
