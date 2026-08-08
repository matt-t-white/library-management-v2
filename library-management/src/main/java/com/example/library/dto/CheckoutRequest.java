package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for checkout request.
 * Contains the user ID and book ID for checkout operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    private Long userId;
    private Long bookId;
}
