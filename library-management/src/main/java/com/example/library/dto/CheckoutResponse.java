package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for checkout/return response.
 * Contains the status, message, and checkout details including due date.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private String status;
    private String message;
    private Long userId;
    private Long itemId;
    private LocalDateTime dueDate;
    private LocalDateTime checkoutDate;
    private String itemType;
    
    // Backward compatibility: bookId aliases to itemId
    public Long getBookId() {
        return itemId;
    }
    
    public void setBookId(Long bookId) {
        this.itemId = bookId;
    }
}
