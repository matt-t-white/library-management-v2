package com.example.library.controller;

import com.example.library.dto.CheckoutRequest;
import com.example.library.dto.CheckoutResponse;
import com.example.library.model.Checkout;
import com.example.library.repository.CheckoutRepository;
import com.example.library.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

/**
 * REST Controller for library operations.
 * 
 * Exposes endpoints for checking out and returning circulation items (Books, DVDs, etc.).
 */
@RestController
@RequestMapping("/api")
public class LibraryController {
    
    @Autowired
    private LibraryService libraryService;
    
    @Autowired
    private CheckoutRepository checkoutRepository;
    
    /**
     * Endpoint to check out an item for a user.
     * 
     * POST /api/checkout
     * 
     * @param request CheckoutRequest containing userId and itemId
     * @return CheckoutResponse with status, message, and due date
     */
    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkoutItem(@RequestBody CheckoutRequest request) {
        try {
            String message = libraryService.checkoutItem(request.getUserId(), request.getItemId());
            
            // Fetch the checkout record to get due date
            Optional<Checkout> checkout = checkoutRepository.findActiveCheckout(request.getUserId(), request.getItemId());
            
            CheckoutResponse response = new CheckoutResponse(
                "success",
                message,
                request.getUserId(),
                request.getItemId(),
                checkout.map(Checkout::getDueDate).orElse(null),
                checkout.map(Checkout::getCheckoutDate).orElse(null),
                checkout.map(c -> c.getItem().getClass().getSimpleName()).orElse("UNKNOWN")
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            CheckoutResponse errorResponse = new CheckoutResponse(
                "error",
                e.getMessage(),
                request.getUserId(),
                request.getItemId(),
                null,
                null,
                null
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
    
    /**
     * Endpoint to return an item for a user.
     * 
     * POST /api/return
     * 
     * @param request CheckoutRequest containing userId and itemId
     * @return CheckoutResponse with status and message
     */
    @PostMapping("/return")
    public ResponseEntity<CheckoutResponse> returnItem(@RequestBody CheckoutRequest request) {
        try {
            String message = libraryService.returnItem(request.getUserId(), request.getItemId());
            
            // Fetch the checkout record to get details
            Optional<Checkout> checkout = checkoutRepository.findActiveCheckout(request.getUserId(), request.getItemId());
            
            CheckoutResponse response = new CheckoutResponse(
                "success",
                message,
                request.getUserId(),
                request.getItemId(),
                checkout.map(Checkout::getDueDate).orElse(null),
                checkout.map(Checkout::getCheckoutDate).orElse(null),
                checkout.map(c -> c.getItem().getClass().getSimpleName()).orElse("UNKNOWN")
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            CheckoutResponse errorResponse = new CheckoutResponse(
                "error",
                e.getMessage(),
                request.getUserId(),
                request.getItemId(),
                null,
                null,
                null
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
    
    /**
     * Backward compatibility endpoint - delegates to checkoutItem.
     * 
     * POST /api/checkout-book
     */
    @PostMapping("/checkout-book")
    public ResponseEntity<CheckoutResponse> checkoutBook(@RequestBody CheckoutRequest request) {
        return checkoutItem(request);
    }
    
    /**
     * Backward compatibility endpoint - delegates to returnItem.
     * 
     * POST /api/return-book
     */
    @PostMapping("/return-book")
    public ResponseEntity<CheckoutResponse> returnBook(@RequestBody CheckoutRequest request) {
        return returnItem(request);
    }
}
