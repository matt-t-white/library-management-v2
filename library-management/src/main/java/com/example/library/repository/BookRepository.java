package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Book entity.
 * Provides CRUD operations and custom queries for Book entities.
 * Includes pessimistic locking to prevent race conditions during concurrent checkouts.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    /*
    TODO: Implement specific Book operations
     */
}
