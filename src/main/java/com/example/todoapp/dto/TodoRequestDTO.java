package com.example.todoapp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO used for creating or updating a {@code Todo}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload for creating or updating a todo item")
public class TodoRequestDTO {

    @NotBlank(message = "Title must not be blank")
    @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
    @Schema(
        description = "Short title of the todo item",
        example = "Buy groceries",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(
        description = "Optional detailed description",
        example = "Milk, eggs, bread, and coffee"
    )
    private String description;

    @Schema(
        description = "Whether the todo is already completed",
        example = "false",
        defaultValue = "false"
    )
    private boolean completed;
}
