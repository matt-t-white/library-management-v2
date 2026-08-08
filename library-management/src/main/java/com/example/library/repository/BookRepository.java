package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;

/**
 * Repository interface for Book entity.
 * 
 * Provides CRUD operations and custom queries for Book entities.
 * Includes pessimistic locking to prevent race conditions during concurrent checkouts.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    /**
     * Retrieves a book by ID with pessimistic write lock.
     * Prevents race conditions by ensuring only one transaction can access the book at a time.
     *
     * 
     * @param id The book ID
     * @return An Optional containing the book if found
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.bookId = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);
}
