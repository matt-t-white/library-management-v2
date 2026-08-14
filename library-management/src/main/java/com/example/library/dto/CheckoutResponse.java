package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for checkout/return response.
 * Contains the status and message of the operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private String status;
    private String message;
    private Long userId;
    private Long itemId;
}
