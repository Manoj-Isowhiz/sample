package com.example.todoapp.config;

import com.example.todoapp.entity.Todo;
import com.example.todoapp.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds the H2 in-memory database with sample todos on startup so the
 * Swagger UI has data to work with immediately.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(TodoRepository todoRepository) {
        return args -> {
            if (todoRepository.count() > 0) {
                log.info("Database already contains data — skipping seed.");
                return;
            }

            log.info("Seeding database with sample todos...");

            todoRepository.save(Todo.builder()
                    .title("Buy groceries")
                    .description("Milk, eggs, bread, and coffee")
                    .completed(false)
                    .build());

            todoRepository.save(Todo.builder()
                    .title("Read Clean Code")
                    .description("Finish chapters 5 through 8 of Robert C. Martin's Clean Code")
                    .completed(false)
                    .build());

            todoRepository.save(Todo.builder()
                    .title("Set up CI/CD pipeline")
                    .description("Configure GitHub Actions for build, test, and deploy stages")
                    .completed(true)
                    .build());

            todoRepository.save(Todo.builder()
                    .title("Write unit tests")
                    .description("Achieve at least 80% code coverage for the service layer")
                    .completed(false)
                    .build());

            todoRepository.save(Todo.builder()
                    .title("Review pull requests")
                    .description("Review and merge open PRs before end of day")
                    .completed(true)
                    .build());

            log.info("Seeded {} sample todos.", todoRepository.count());
        };
    }
}
