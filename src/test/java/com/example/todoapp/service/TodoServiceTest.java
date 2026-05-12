package com.example.todoapp.service;

import com.example.todoapp.dto.TodoRequestDTO;
import com.example.todoapp.dto.TodoResponseDTO;
import com.example.todoapp.entity.Todo;
import com.example.todoapp.exception.BadRequestException;
import com.example.todoapp.exception.ResourceNotFoundException;
import com.example.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService unit tests")
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Todo sampleTodo;

    @BeforeEach
    void setUp() {
        sampleTodo = Todo.builder()
                .id(1L)
                .title("Sample Todo")
                .description("A sample description")
                .completed(false)
                .build();
        // Manually set timestamps since @PrePersist won't fire in unit tests
        sampleTodo.setCreatedAt(LocalDateTime.now());
        sampleTodo.setUpdatedAt(LocalDateTime.now());
    }

    // -----------------------------------------------------------------------
    // getAllTodos
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getAllTodos()")
    class GetAllTodos {

        @Test
        @DisplayName("returns all todos as DTOs")
        void returnsAllTodos() {
            when(todoRepository.findAll()).thenReturn(List.of(sampleTodo));

            List<TodoResponseDTO> result = todoService.getAllTodos();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).isEqualTo("Sample Todo");
            verify(todoRepository).findAll();
        }

        @Test
        @DisplayName("returns empty list when no todos exist")
        void returnsEmptyList() {
            when(todoRepository.findAll()).thenReturn(List.of());

            List<TodoResponseDTO> result = todoService.getAllTodos();

            assertThat(result).isEmpty();
        }
    }

    // -----------------------------------------------------------------------
    // getTodoById
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getTodoById()")
    class GetTodoById {

        @Test
        @DisplayName("returns DTO when todo exists")
        void returnsTodoWhenFound() {
            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));

            TodoResponseDTO result = todoService.getTodoById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Sample Todo");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when todo does not exist")
        void throwsWhenNotFound() {
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> todoService.getTodoById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // -----------------------------------------------------------------------
    // createTodo
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("createTodo()")
    class CreateTodo {

        @Test
        @DisplayName("saves and returns new todo")
        void savesNewTodo() {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("New Todo")
                    .description("New description")
                    .completed(false)
                    .build();

            when(todoRepository.save(any(Todo.class))).thenReturn(sampleTodo);

            TodoResponseDTO result = todoService.createTodo(request);

            assertThat(result).isNotNull();
            verify(todoRepository).save(any(Todo.class));
        }

        @Test
        @DisplayName("sets completedAt when created with completed=true")
        void setsCompletedAtWhenCreatedCompleted() {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("Already Done")
                    .completed(true)
                    .build();

            Todo completedTodo = Todo.builder()
                    .id(2L)
                    .title("Already Done")
                    .completed(true)
                    .completedAt(LocalDateTime.now())
                    .build();
            completedTodo.setCreatedAt(LocalDateTime.now());
            completedTodo.setUpdatedAt(LocalDateTime.now());

            when(todoRepository.save(any(Todo.class))).thenReturn(completedTodo);

            TodoResponseDTO result = todoService.createTodo(request);

            assertThat(result.getCompletedAt()).isNotNull();
        }
    }

    // -----------------------------------------------------------------------
    // updateTodo
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("updateTodo()")
    class UpdateTodo {

        @Test
        @DisplayName("updates and returns modified todo")
        void updatesExistingTodo() {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("Updated Title")
                    .description("Updated description")
                    .completed(false)
                    .build();

            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
            when(todoRepository.save(any(Todo.class))).thenReturn(sampleTodo);

            TodoResponseDTO result = todoService.updateTodo(1L, request);

            assertThat(result).isNotNull();
            verify(todoRepository).save(any(Todo.class));
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when todo does not exist")
        void throwsWhenNotFound() {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("Title")
                    .build();

            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> todoService.updateTodo(99L, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // -----------------------------------------------------------------------
    // markComplete
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("markComplete()")
    class MarkComplete {

        @Test
        @DisplayName("marks an incomplete todo as complete")
        void marksAsComplete() {
            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
            when(todoRepository.save(any(Todo.class))).thenReturn(sampleTodo);

            todoService.markComplete(1L);

            verify(todoRepository).save(argThat(t -> t.isCompleted() && t.getCompletedAt() != null));
        }

        @Test
        @DisplayName("throws BadRequestException when todo is already completed")
        void throwsWhenAlreadyCompleted() {
            sampleTodo.setCompleted(true);
            sampleTodo.setCompletedAt(LocalDateTime.now());

            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));

            assertThatThrownBy(() -> todoService.markComplete(1L))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("already completed");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when todo does not exist")
        void throwsWhenNotFound() {
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> todoService.markComplete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // -----------------------------------------------------------------------
    // deleteTodo
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("deleteTodo()")
    class DeleteTodo {

        @Test
        @DisplayName("deletes an existing todo")
        void deletesExistingTodo() {
            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));

            todoService.deleteTodo(1L);

            verify(todoRepository).delete(sampleTodo);
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when todo does not exist")
        void throwsWhenNotFound() {
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> todoService.deleteTodo(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
