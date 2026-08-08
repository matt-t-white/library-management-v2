package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LibraryService.
 * 
 * Tests cover checkout and return operations, including success and error scenarios.
 */
@DisplayName("LibraryService Tests")
@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private LibraryService libraryService;
    
    private Book book;
    private User user;

    @BeforeEach
    void setUp() {

        book = new Book();
        book.setBookId(1L);
        book.setTitle("Java Programming");
        book.setAuthor("Joshua Bloch");
        book.setAvailable(true);

        user = new User();
        user.setUserId(1L);
        user.setName("John Doe");
    }
    
    @Test
    @DisplayName("Should successfully checkout an available book")
    void testCheckoutBook_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        String result = libraryService.checkoutBook(1L, 1L);
        
        assertTrue(result.contains("successfully checked out"));
        assertFalse(book.isAvailable());
        assertTrue(user.getCheckedOutBooks().contains(book));
        
        verify(bookRepository, times(1)).save(book);
        verify(userRepository, times(1)).save(user);
    }
    
    @Test
    @DisplayName("Should fail to checkout a book when user does not exist")
    void testCheckoutBook_UserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutBook(99L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("User not found"));
    }
    
    @Test
    @DisplayName("Should fail to checkout a book when book does not exist")
    void testCheckoutBook_BookNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutBook(1L, 99L)
        );
        
        assertTrue(exception.getMessage().contains("Book not found"));
    }
    
    @Test
    @DisplayName("Should fail to checkout a book when it is not available")
    void testCheckoutBook_BookNotAvailable() {
        book.setAvailable(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutBook(1L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("not available"));
    }
    
    @Test
    @DisplayName("Should successfully return a checked-out book")
    void testReturnBook_Success() {
        user.addBook(book);
        book.setAvailable(false);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        String result = libraryService.returnBook(1L, 1L);
        
        assertTrue(result.contains("successfully returned"));
        assertTrue(book.isAvailable());
        assertFalse(user.getCheckedOutBooks().contains(book));
        
        verify(bookRepository, times(1)).save(book);
        verify(userRepository, times(1)).save(user);
    }
    
    @Test
    @DisplayName("Should fail to return a book when user does not exist")
    void testReturnBook_UserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnBook(99L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("User not found"));
    }
    
    @Test
    @DisplayName("Should fail to return a book when book does not exist")
    void testReturnBook_BookNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnBook(1L, 99L)
        );
        
        assertTrue(exception.getMessage().contains("Book not found"));
    }
    
    @Test
    @DisplayName("Should fail to return a book that user has not checked out")
    void testReturnBook_BookNotCheckedOut() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnBook(1L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("has not checked out"));
    }
    
    @Test
    @DisplayName("Should handle multiple checkouts for same user (Many)")
    void testCheckoutMultipleBooks() {
        Book book2 = new Book();
        book2.setBookId(2L);
        book2.setTitle("Design Patterns");
        book2.setAuthor("Gang of Four");
        book2.setAvailable(true);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        libraryService.checkoutBook(1L, 1L);
        
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book2));
        libraryService.checkoutBook(1L, 2L);
        
        assertEquals(2, user.getCheckedOutBooks().size());
        assertTrue(user.getCheckedOutBooks().contains(book));
        assertTrue(user.getCheckedOutBooks().contains(book2));
    }

    @Test
    @DisplayName("Should handle returning the only checked-out book (One)")
    void testReturnBook_OneEdgeCase() {
        // user has exactly one book
        user.addBook(book);
        book.setAvailable(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));

        String result = libraryService.returnBook(1L, 1L);

        assertTrue(result.contains("successfully returned"));
        assertTrue(book.isAvailable());
        assertEquals(0, user.getCheckedOutBooks().size());
    }

    @Test
    @DisplayName("Should allow many checkouts without limit (Many stress)")
    void testCheckoutManyBooks() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        int N = 20;
        for (long i = 1L; i <= N; i++) {
            Book b = new Book();
            b.setBookId(i);
            b.setTitle("Book " + i);
            b.setAuthor("Author " + i);
            b.setAvailable(true);
            when(bookRepository.findByIdForUpdate(i)).thenReturn(Optional.of(b));

            libraryService.checkoutBook(1L, i);
        }

        assertEquals(N, user.getCheckedOutBooks().size());
    }
}
