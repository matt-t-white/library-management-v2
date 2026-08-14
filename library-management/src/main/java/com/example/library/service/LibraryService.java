package com.example.library.service;

import com.example.library.model.CirculationItem;
import com.example.library.model.User;
import com.example.library.repository.CirculationItemRepository;
import com.example.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for managing library operations.
 * <p>
 * Handles business logic for book checkout and return operations,
 * including validation and state management.
 */
@Service
public class LibraryService {

    @Autowired
    private CirculationItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Checks out a book for a user.
     * <p>
     * Validates that both user and book exist, and that the book is available.
     * Marks the book as unavailable and adds it to the user's checked-out list.
     *
     * @param userId The ID of the user checking out the book
     * @param itemId The ID of the book to check out
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or book not found, or book not available
     */
    @Transactional
    public String checkoutItem(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Use pessimistic locking to prevent race conditions
        CirculationItem item = itemRepository.findByIdForUpdate(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + itemId));

        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Book is not available for checkout");
        }

        item.setAvailable(false);
        user.addItem(item);

        itemRepository.save(item);
        userRepository.save(user);

        return "Book with ID " + itemId + " successfully checked out by user " + userId;
    }

    /**
     * Returns a book that was previously checked out by a user.
     * <p>
     * Validates that the book is in the user's checked-out list and marks it as available.
     * Removes the book from the user's checked-out list.
     *
     * @param userId The ID of the user returning the book
     * @param itemId The ID of the book to return
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or book not found, or book not checked out by user
     */
    @Transactional
    public String returnBook(Long userId, Long itemId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Use pessimistic locking to prevent race conditions
        CirculationItem item = itemRepository.findByIdForUpdate(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + itemId));

        if (!user.getCheckedOutItems().contains(item)) {
            throw new IllegalArgumentException("User has not checked out this book");
        }

        item.setAvailable(true);
        user.removeItem(item);

        itemRepository.save(item);
        userRepository.save(user);

        return "Book with ID " + itemId + " successfully returned by user " + userId;
    }
}
