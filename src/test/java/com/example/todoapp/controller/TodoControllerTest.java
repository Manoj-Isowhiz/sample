package com.example.todoapp.controller;

import com.example.todoapp.dto.TodoRequestDTO;
import com.example.todoapp.dto.TodoResponseDTO;
import com.example.todoapp.exception.GlobalExceptionHandler;
import com.example.todoapp.exception.ResourceNotFoundException;
import com.example.todoapp.service.TodoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("TodoController integration tests (MockMvc)")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    private TodoResponseDTO sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = TodoResponseDTO.builder()
                .id(1L)
                .title("Sample Todo")
                .description("A sample description")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // -----------------------------------------------------------------------
    // GET /api/todos
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/todos")
    class GetAllTodos {

        @Test
        @DisplayName("returns 200 with list of todos")
        void returns200WithTodos() throws Exception {
            when(todoService.getAllTodos()).thenReturn(List.of(sampleResponse));

            mockMvc.perform(get("/api/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].title").value("Sample Todo"));
        }

        @Test
        @DisplayName("filters by completed=true when query param is provided")
        void filtersByCompletedStatus() throws Exception {
            when(todoService.getTodosByStatus(true)).thenReturn(List.of());

            mockMvc.perform(get("/api/todos").param("completed", "true"))
                    .andExpect(status().isOk());

            verify(todoService).getTodosByStatus(true);
            verify(todoService, never()).getAllTodos();
        }
    }

    // -----------------------------------------------------------------------
    // GET /api/todos/{id}
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/todos/{id}")
    class GetTodoById {

        @Test
        @DisplayName("returns 200 when todo exists")
        void returns200WhenFound() throws Exception {
            when(todoService.getTodoById(1L)).thenReturn(sampleResponse);

            mockMvc.perform(get("/api/todos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").value("Sample Todo"));
        }

        @Test
        @DisplayName("returns 404 when todo does not exist")
        void returns404WhenNotFound() throws Exception {
            when(todoService.getTodoById(99L))
                    .thenThrow(new ResourceNotFoundException("Todo", 99L));

            mockMvc.perform(get("/api/todos/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
    }

    // -----------------------------------------------------------------------
    // POST /api/todos
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("POST /api/todos")
    class CreateTodo {

        @Test
        @DisplayName("returns 201 with created todo")
        void returns201OnCreate() throws Exception {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("New Todo")
                    .description("Description")
                    .build();

            when(todoService.createTodo(any(TodoRequestDTO.class))).thenReturn(sampleResponse);

            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1));
        }

        @Test
        @DisplayName("returns 400 when title is blank")
        void returns400WhenTitleBlank() throws Exception {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("")
                    .build();

            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors").isArray());
        }
    }

    // -----------------------------------------------------------------------
    // PUT /api/todos/{id}
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("PUT /api/todos/{id}")
    class UpdateTodo {

        @Test
        @DisplayName("returns 200 with updated todo")
        void returns200OnUpdate() throws Exception {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("Updated Title")
                    .build();

            when(todoService.updateTodo(eq(1L), any(TodoRequestDTO.class))).thenReturn(sampleResponse);

            mockMvc.perform(put("/api/todos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("returns 404 when todo does not exist")
        void returns404WhenNotFound() throws Exception {
            TodoRequestDTO request = TodoRequestDTO.builder()
                    .title("Title")
                    .build();

            when(todoService.updateTodo(eq(99L), any(TodoRequestDTO.class)))
                    .thenThrow(new ResourceNotFoundException("Todo", 99L));

            mockMvc.perform(put("/api/todos/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    // -----------------------------------------------------------------------
    // PUT /api/todos/{id}/complete
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("PUT /api/todos/{id}/complete")
    class MarkComplete {

        @Test
        @DisplayName("returns 200 when todo is marked complete")
        void returns200OnComplete() throws Exception {
            TodoResponseDTO completed = TodoResponseDTO.builder()
                    .id(1L)
                    .title("Sample Todo")
                    .completed(true)
                    .completedAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(todoService.markComplete(1L)).thenReturn(completed);

            mockMvc.perform(put("/api/todos/1/complete"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.completed").value(true));
        }
    }

    // -----------------------------------------------------------------------
    // DELETE /api/todos/{id}
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("DELETE /api/todos/{id}")
    class DeleteTodo {

        @Test
        @DisplayName("returns 204 on successful deletion")
        void returns204OnDelete() throws Exception {
            doNothing().when(todoService).deleteTodo(1L);

            mockMvc.perform(delete("/api/todos/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("returns 404 when todo does not exist")
        void returns404WhenNotFound() throws Exception {
            doThrow(new ResourceNotFoundException("Todo", 99L))
                    .when(todoService).deleteTodo(99L);

            mockMvc.perform(delete("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
