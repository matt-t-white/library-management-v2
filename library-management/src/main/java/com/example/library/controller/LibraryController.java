package com.example.library.controller;

import com.example.library.dto.CheckoutRequest;
import com.example.library.dto.CheckoutResponse;
import com.example.library.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for library operations.
 * 
 * Exposes endpoints for checking out and returning books.
 */
@RestController
@RequestMapping("/api")
public class LibraryController {
    
    @Autowired
    private LibraryService libraryService;
    
    /**
     * Endpoint to check out a book for a user.
     * 
     * POST /api/checkout
     * 
     * @param request CheckoutRequest containing userId and bookId
     * @return CheckoutResponse with status and message
     */
    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkoutBook(@RequestBody CheckoutRequest request) {
        try {
            String message = libraryService.checkoutBook(request.getUserId(), request.getBookId());
            CheckoutResponse response = new CheckoutResponse(
                "success",
                message,
                request.getUserId(),
                request.getBookId()
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            CheckoutResponse errorResponse = new CheckoutResponse(
                "error",
                e.getMessage(),
                request.getUserId(),
                request.getBookId()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
    
    /**
     * Endpoint to return a book for a user.
     * 
     * POST /api/return
     * 
     * @param request CheckoutRequest containing userId and bookId
     * @return CheckoutResponse with status and message
     */
    @PostMapping("/return")
    public ResponseEntity<CheckoutResponse> returnBook(@RequestBody CheckoutRequest request) {
        try {
            String message = libraryService.returnBook(request.getUserId(), request.getBookId());
            CheckoutResponse response = new CheckoutResponse(
                "success",
                message,
                request.getUserId(),
                request.getBookId()
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            CheckoutResponse errorResponse = new CheckoutResponse(
                "error",
                e.getMessage(),
                request.getUserId(),
                request.getBookId()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
