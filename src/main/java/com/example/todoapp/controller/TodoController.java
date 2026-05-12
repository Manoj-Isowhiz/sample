package com.example.todoapp.controller;

import com.example.todoapp.dto.TodoRequestDTO;
import com.example.todoapp.dto.TodoResponseDTO;
import com.example.todoapp.exception.ErrorResponse;
import com.example.todoapp.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for Todo items.
 *
 * <p>Base path: {@code /api/todos}
 */
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Tag(name = "Todos", description = "Operations for managing to-do items")
public class TodoController {

    private final TodoService todoService;

    // -----------------------------------------------------------------------
    // GET /api/todos
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Get all todos",
        description = "Returns a list of all todo items. Optionally filter by completion status using the `completed` query parameter."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "List of todos retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = TodoResponseDTO.class))
            )
        )
    })
    @GetMapping
    public ResponseEntity<List<TodoResponseDTO>> getAllTodos(
            @Parameter(description = "Filter by completion status. Omit to return all todos.")
            @RequestParam(required = false) Boolean completed) {

        List<TodoResponseDTO> todos = (completed != null)
                ? todoService.getTodosByStatus(completed)
                : todoService.getAllTodos();

        return ResponseEntity.ok(todos);
    }

    // -----------------------------------------------------------------------
    // GET /api/todos/{id}
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Get a todo by ID",
        description = "Returns a single todo item identified by its numeric ID."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Todo found and returned",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = TodoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Todo not found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<TodoResponseDTO> getTodoById(
            @Parameter(description = "ID of the todo to retrieve", required = true, example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(todoService.getTodoById(id));
    }

    // -----------------------------------------------------------------------
    // POST /api/todos
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Create a new todo",
        description = "Creates a new todo item with the provided title and optional description."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Todo created successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = TodoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request body (e.g. blank title)",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<TodoResponseDTO> createTodo(
            @Parameter(description = "Todo details", required = true)
            @Valid @RequestBody TodoRequestDTO request) {

        TodoResponseDTO created = todoService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // -----------------------------------------------------------------------
    // PUT /api/todos/{id}
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Update an existing todo",
        description = "Replaces the title, description, and completion status of an existing todo."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Todo updated successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = TodoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Todo not found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<TodoResponseDTO> updateTodo(
            @Parameter(description = "ID of the todo to update", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Updated todo details", required = true)
            @Valid @RequestBody TodoRequestDTO request) {

        return ResponseEntity.ok(todoService.updateTodo(id, request));
    }

    // -----------------------------------------------------------------------
    // PUT /api/todos/{id}/complete
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Mark a todo as complete",
        description = "Sets the `completed` flag to true and records the completion timestamp. Returns 400 if the todo is already completed."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Todo marked as complete",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = TodoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Todo is already completed",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Todo not found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}/complete")
    public ResponseEntity<TodoResponseDTO> markComplete(
            @Parameter(description = "ID of the todo to complete", required = true, example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(todoService.markComplete(id));
    }

    // -----------------------------------------------------------------------
    // DELETE /api/todos/{id}
    // -----------------------------------------------------------------------

    @Operation(
        summary = "Delete a todo",
        description = "Permanently removes a todo item by its ID."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Todo deleted successfully (no content)"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Todo not found",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @Parameter(description = "ID of the todo to delete", required = true, example = "1")
            @PathVariable Long id) {

        todoService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }
}
