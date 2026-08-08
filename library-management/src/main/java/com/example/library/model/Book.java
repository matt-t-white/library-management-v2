package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a Book in the library system.
 * 
 * This class maintains information about a book including its details
 * and current availability status.
 */
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookId;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false)
    private String author;
    
    @Column(nullable = false)
    private boolean isAvailable = true;
    
    /**
     * Gets the book ID.
     */
    public Long getBookId() {
        return bookId;
    }
    
    /**
     * Sets the book ID.
     */
    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
    
    /**
     * Gets the book title.
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * Sets the book title.
     */
    public void setTitle(String title) {
        this.title = title;
    }
    
    /**
     * Gets the book author.
     */
    public String getAuthor() {
        return author;
    }
    
    /**
     * Sets the book author.
     */
    public void setAuthor(String author) {
        this.author = author;
    }
    
    /**
     * Checks if the book is available.
     */
    public boolean isAvailable() {
        return isAvailable;
    }
    
    /**
     * Sets the availability status of the book.
     */
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
