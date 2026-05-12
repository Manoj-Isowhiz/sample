package com.example.todoapp.repository;

import com.example.todoapp.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Todo} entities.
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /** Returns all todos that match the given completion status. */
    List<Todo> findByCompleted(boolean completed);

    /** Returns all todos whose title contains the given string (case-insensitive). */
    List<Todo> findByTitleContainingIgnoreCase(String title);

    /** Returns the count of incomplete todos. */
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.completed = false")
    long countPending();
}
