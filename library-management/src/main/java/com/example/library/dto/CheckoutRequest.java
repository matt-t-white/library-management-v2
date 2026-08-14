package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for checkout request.
 * Contains the user ID and item ID for checkout operation.
 * 
 * Supports checking out any circulation item type (Book, DVD, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    private Long userId;
    private Long itemId;
    
    // Backward compatibility: bookId aliases to itemId
    public Long getBookId() {
        return itemId;
    }
    
    public void setBookId(Long bookId) {
        this.itemId = bookId;
    }
}
