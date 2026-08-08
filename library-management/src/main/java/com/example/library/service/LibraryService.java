package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for managing library operations.
 * 
 * Handles business logic for book checkout and return operations,
 * including validation and state management.
 */
@Service
public class LibraryService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Checks out a book for a user.
     * 
     * Validates that both user and book exist, and that the book is available.
     * Marks the book as unavailable and adds it to the user's checked-out list.
     * 
     * @param userId The ID of the user checking out the book
     * @param bookId The ID of the book to check out
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or book not found, or book not available
     */
    @Transactional
    public String checkoutBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Use pessimistic locking to prevent race conditions
        Book book = bookRepository.findByIdForUpdate(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));
        
        if (!book.isAvailable()) {
            throw new IllegalArgumentException("Book is not available for checkout");
        }
        
        book.setAvailable(false);
        user.addBook(book);
        
        bookRepository.save(book);
        userRepository.save(user);
        
        return "Book with ID " + bookId + " successfully checked out by user " + userId;
    }
    
    /**
     * Returns a book that was previously checked out by a user.
     * 
     * Validates that the book is in the user's checked-out list and marks it as available.
     * Removes the book from the user's checked-out list.
     * 
     * @param userId The ID of the user returning the book
     * @param bookId The ID of the book to return
     * @return A message indicating success or failure
     * @throws IllegalArgumentException if user or book not found, or book not checked out by user
     */
    @Transactional
    public String returnBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Use pessimistic locking to prevent race conditions
        Book book = bookRepository.findByIdForUpdate(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));
        
        if (!user.getCheckedOutBooks().contains(book)) {
            throw new IllegalArgumentException("User has not checked out this book");
        }
        
        book.setAvailable(true);
        user.removeBook(book);
        
        bookRepository.save(book);
        userRepository.save(user);
        
        return "Book with ID " + bookId + " successfully returned by user " + userId;
    }
}
