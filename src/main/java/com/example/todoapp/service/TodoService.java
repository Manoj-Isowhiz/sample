package com.example.todoapp.service;

import com.example.todoapp.dto.TodoRequestDTO;
import com.example.todoapp.dto.TodoResponseDTO;
import com.example.todoapp.entity.Todo;
import com.example.todoapp.exception.BadRequestException;
import com.example.todoapp.exception.ResourceNotFoundException;
import com.example.todoapp.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic layer for Todo operations.
 *
 * <p>All public methods are transactional. Read-only methods use
 * {@code readOnly = true} for a small performance gain.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;

    // -----------------------------------------------------------------------
    // Read operations
    // -----------------------------------------------------------------------

    /**
     * Returns every todo in the database, ordered by creation time (newest first).
     */
    @Transactional(readOnly = true)
    public List<TodoResponseDTO> getAllTodos() {
        log.debug("Fetching all todos");
        return todoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Returns todos filtered by completion status.
     */
    @Transactional(readOnly = true)
    public List<TodoResponseDTO> getTodosByStatus(boolean completed) {
        log.debug("Fetching todos with completed={}", completed);
        return todoRepository.findByCompleted(completed)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    /**
     * Returns a single todo by its ID.
     *
     * @throws ResourceNotFoundException if no todo exists with the given ID
     */
    @Transactional(readOnly = true)
    public TodoResponseDTO getTodoById(Long id) {
        log.debug("Fetching todo with id={}", id);
        Todo todo = findByIdOrThrow(id);
        return toResponseDTO(todo);
    }

    // -----------------------------------------------------------------------
    // Write operations
    // -----------------------------------------------------------------------

    /**
     * Persists a new todo and returns the saved entity as a DTO.
     */
    @Transactional
    public TodoResponseDTO createTodo(TodoRequestDTO request) {
        log.info("Creating new todo with title='{}'", request.getTitle());

        Todo todo = Todo.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .completed(request.isCompleted())
                .build();

        if (request.isCompleted()) {
            todo.setCompletedAt(LocalDateTime.now());
        }

        Todo saved = todoRepository.save(todo);
        log.info("Created todo with id={}", saved.getId());
        return toResponseDTO(saved);
    }

    /**
     * Replaces the fields of an existing todo with the values from the request DTO.
     *
     * @throws ResourceNotFoundException if no todo exists with the given ID
     */
    @Transactional
    public TodoResponseDTO updateTodo(Long id, TodoRequestDTO request) {
        log.info("Updating todo with id={}", id);

        Todo todo = findByIdOrThrow(id);

        todo.setTitle(request.getTitle().trim());
        todo.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);

        // Handle completion state change
        if (request.isCompleted() && !todo.isCompleted()) {
            todo.setCompleted(true);
            todo.setCompletedAt(LocalDateTime.now());
        } else if (!request.isCompleted() && todo.isCompleted()) {
            todo.setCompleted(false);
            todo.setCompletedAt(null);
        }

        Todo saved = todoRepository.save(todo);
        log.info("Updated todo with id={}", saved.getId());
        return toResponseDTO(saved);
    }

    /**
     * Marks a todo as completed. Idempotent — calling it on an already-completed
     * todo throws a {@link BadRequestException}.
     *
     * @throws ResourceNotFoundException if no todo exists with the given ID
     * @throws BadRequestException       if the todo is already completed
     */
    @Transactional
    public TodoResponseDTO markComplete(Long id) {
        log.info("Marking todo id={} as complete", id);

        Todo todo = findByIdOrThrow(id);

        if (todo.isCompleted()) {
            throw new BadRequestException("Todo with id " + id + " is already completed.");
        }

        todo.setCompleted(true);
        todo.setCompletedAt(LocalDateTime.now());

        Todo saved = todoRepository.save(todo);
        log.info("Todo id={} marked as complete", saved.getId());
        return toResponseDTO(saved);
    }

    /**
     * Deletes a todo by its ID.
     *
     * @throws ResourceNotFoundException if no todo exists with the given ID
     */
    @Transactional
    public void deleteTodo(Long id) {
        log.info("Deleting todo with id={}", id);
        Todo todo = findByIdOrThrow(id);
        todoRepository.delete(todo);
        log.info("Deleted todo with id={}", id);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Todo findByIdOrThrow(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", id));
    }

    private TodoResponseDTO toResponseDTO(Todo todo) {
        return TodoResponseDTO.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.isCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .completedAt(todo.getCompletedAt())
                .build();
    }
}
