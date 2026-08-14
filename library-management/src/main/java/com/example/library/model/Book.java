package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Entity representing a Book in the library system.
 * 
 * Extends CirculationItem to support polymorphic checkout/return operations.
 * Inherits common fields (title, creator, isAvailable, checkoutPolicy) and
 * can store book-specific attributes as needed.
 */
@Entity
@DiscriminatorValue("BOOK")
@NoArgsConstructor
public class Book extends CirculationItem {
    
    /**
     * Gets the book ID (inherited from CirculationItem as itemId).
     * Provided for backward compatibility.
     */
    public Long getBookId() {
        return getItemId();
    }
    
    /**
     * Sets the book ID (inherited from CirculationItem as itemId).
     * Provided for backward compatibility.
     */
    public void setBookId(Long bookId) {
        setItemId(bookId);
    }
    
    /**
     * Gets the book author (inherited from CirculationItem as creator).
     * Provided for backward compatibility.
     */
    public String getAuthor() {
        return getCreator();
    }
    
    /**
     * Sets the book author (inherited from CirculationItem as creator).
     * Provided for backward compatibility.
     */
    public void setAuthor(String author) {
        setCreator(author);
    }
}
