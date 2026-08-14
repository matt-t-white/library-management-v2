package com.example.library.service;

import com.example.library.model.CirculationItem;
import com.example.library.model.Checkout;
import com.example.library.model.User;
import com.example.library.policy.CheckoutPolicyResolver;
import com.example.library.repository.CheckoutRepository;
import com.example.library.repository.CirculationItemRepository;
import com.example.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service class for managing library operations.
 * 
 * Handles business logic for circulation item checkout and return operations,
 * including validation, state management, and due date calculation based on
 * configurable checkout policies.
 */
@Service
public class LibraryService {
    
    @Autowired
    private CirculationItemRepository circulationItemRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CheckoutRepository checkoutRepository;
    
    @Autowired
    private CheckoutPolicyResolver policyResolver;
    
    /**
     * Checks out a circulation item for a user.
     * 
     * Validates that both user and item exist, and that the item is available.
     * Creates a Checkout record with a due date calculated based on the item's
     * checkout policy. Marks the item as unavailable.
     * 
     * @param userId The ID of the user checking out the item
     * @param itemId The ID of the item to check out
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or item not found, or item not available
     */
    @Transactional
    public String checkoutItem(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Use pessimistic locking to prevent race conditions
        CirculationItem item = circulationItemRepository.findByIdForUpdate(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + itemId));
        
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Item is not available for checkout");
        }
        
        // Resolve the checkout policy and calculate due date
        int checkoutDays = policyResolver.resolvePolicy(item.getCheckoutPolicy()).getCheckoutDays();
        LocalDateTime dueDate = LocalDateTime.now().plusDays(checkoutDays);
        
        // Create checkout record
        Checkout checkout = new Checkout();
        checkout.setUser(user);
        checkout.setItem(item);
        checkout.setCheckoutDate(LocalDateTime.now());
        checkout.setDueDate(dueDate);
        
        // Mark item as unavailable and persist checkout
        item.setAvailable(false);
        user.addCheckout(checkout);
        
        circulationItemRepository.save(item);
        checkoutRepository.save(checkout);
        
        return "Item with ID " + itemId + " successfully checked out by user " + userId + 
               " (due date: " + dueDate + ")";
    }
    
    /**
     * Returns a circulation item that was previously checked out by a user.
     * 
     * Validates that the item is in the user's active checkouts and marks it as available.
     * Records the return date in the Checkout record.
     * 
     * @param userId The ID of the user returning the item
     * @param itemId The ID of the item to return
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or item not found, or item not checked out by user
     */
    @Transactional
    public String returnItem(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Use pessimistic locking to prevent race conditions
        CirculationItem item = circulationItemRepository.findByIdForUpdate(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + itemId));
        
        // Find the active checkout
        Optional<Checkout> checkoutOpt = checkoutRepository.findActiveCheckout(userId, itemId);
        if (checkoutOpt.isEmpty()) {
            throw new IllegalArgumentException("User has not checked out this item");
        }
        
        Checkout checkout = checkoutOpt.get();
        checkout.setReturnDate(LocalDateTime.now());
        
        // Mark item as available
        item.setAvailable(true);
        
        circulationItemRepository.save(item);
        checkoutRepository.save(checkout);
        
        return "Item with ID " + itemId + " successfully returned by user " + userId;
    }
    
    /**
     * Backward compatibility method - checks out a book.
     * Delegates to checkoutItem().
     * 
     * @param userId The ID of the user checking out the book
     * @param bookId The ID of the book to check out
     * @return A message indicating success or failure
     */
    @Transactional
    public String checkoutBook(Long userId, Long bookId) {
        return checkoutItem(userId, bookId);
    }
    
    /**
     * Backward compatibility method - returns a book.
     * Delegates to returnItem().
     * 
     * @param userId The ID of the user returning the book
     * @param bookId The ID of the book to return
     * @return A message indicating success or failure
     */
    @Transactional
    public String returnBook(Long userId, Long bookId) {
        return returnItem(userId, bookId);
    }
}
