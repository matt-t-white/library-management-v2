package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.CirculationItem;
import com.example.library.model.Checkout;
import com.example.library.model.DVD;
import com.example.library.model.User;
import com.example.library.policy.CheckoutPolicy;
import com.example.library.policy.CheckoutPolicyResolver;
import com.example.library.policy.CheckoutPolicyType;
import com.example.library.policy.StandardCheckoutPolicy;
import com.example.library.repository.CheckoutRepository;
import com.example.library.repository.CirculationItemRepository;
import com.example.library.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LibraryService.
 * 
 * Tests cover checkout and return operations for multiple item types (Books, DVDs),
 * due date calculations, and error scenarios.
 */
@DisplayName("LibraryService Tests")
@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {
    
    @Mock
    private CirculationItemRepository circulationItemRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private CheckoutRepository checkoutRepository;
    
    @Mock
    private CheckoutPolicyResolver policyResolver;
    
    @InjectMocks
    private LibraryService libraryService;
    
    private Book book;
    private DVD dvd;
    private User user;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setItemId(1L);
        book.setTitle("Java Programming");
        book.setCreator("Joshua Bloch");
        book.setAvailable(true);
        book.setCheckoutPolicy(CheckoutPolicyType.STANDARD);
        
        dvd = new DVD();
        dvd.setItemId(2L);
        dvd.setTitle("Inception");
        dvd.setCreator("Christopher Nolan");
        dvd.setAvailable(true);
        dvd.setCheckoutPolicy(CheckoutPolicyType.POPULAR_ITEM);
        dvd.setRuntime(148);
        dvd.setGenre("Sci-Fi");

        user = new User();
        user.setUserId(1L);
        user.setName("John Doe");
    }
    
    @Test
    @DisplayName("Should successfully checkout an available book with standard policy (14 days)")
    void testCheckoutItem_Book_Success() {
        StandardCheckoutPolicy policy = new StandardCheckoutPolicy();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(policyResolver.resolvePolicy(CheckoutPolicyType.STANDARD)).thenReturn(policy);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        String result = libraryService.checkoutItem(1L, 1L);
        
        assertTrue(result.contains("successfully checked out"));
        assertTrue(result.contains("due date"));
        assertFalse(book.isAvailable());
        
        ArgumentCaptor<Checkout> checkoutCaptor = ArgumentCaptor.forClass(Checkout.class);
        verify(checkoutRepository, times(1)).save(checkoutCaptor.capture());
        Checkout savedCheckout = checkoutCaptor.getValue();
        assertEquals(1L, savedCheckout.getUser().getUserId());
        assertEquals(1L, savedCheckout.getItem().getItemId());
        assertNotNull(savedCheckout.getDueDate());
    }
    
    @Test
    @DisplayName("Should successfully checkout a DVD with popular item policy (7 days)")
    void testCheckoutItem_DVD_Success() {
        com.example.library.policy.PopularItemCheckoutPolicy popularPolicy = new com.example.library.policy.PopularItemCheckoutPolicy();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(dvd));
        when(policyResolver.resolvePolicy(CheckoutPolicyType.POPULAR_ITEM)).thenReturn(popularPolicy);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        String result = libraryService.checkoutItem(1L, 2L);
        
        assertTrue(result.contains("successfully checked out"));
        assertFalse(dvd.isAvailable());
        
        ArgumentCaptor<Checkout> checkoutCaptor = ArgumentCaptor.forClass(Checkout.class);
        verify(checkoutRepository, times(1)).save(checkoutCaptor.capture());
        Checkout savedCheckout = checkoutCaptor.getValue();
        
        // Due date should be 7 days from now (popular item policy)
        LocalDate expectedDueDate = LocalDate.now().plusDays(7);
        assertTrue(Math.abs(savedCheckout.getDueDate().toSecondOfDay() - expectedDueDate.toSecondOfDay()) < 60);
    }
    
    @Test
    @DisplayName("Should fail to checkout an item when user does not exist")
    void testCheckoutItem_UserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutItem(99L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("User not found"));
    }
    
    @Test
    @DisplayName("Should fail to checkout an item when item does not exist")
    void testCheckoutItem_ItemNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutItem(1L, 99L)
        );
        
        assertTrue(exception.getMessage().contains("Item not found"));
    }
    
    @Test
    @DisplayName("Should fail to checkout an item when it is not available")
    void testCheckoutItem_ItemNotAvailable() {
        book.setAvailable(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.checkoutItem(1L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("not available"));
    }
    
    @Test
    @DisplayName("Should successfully return a checked-out item")
    void testReturnItem_Success() {
        book.setAvailable(false);
        Checkout checkout = new Checkout();
        checkout.setCheckoutId(1L);
        checkout.setUser(user);
        checkout.setItem(book);
        checkout.setCheckoutDate(LocalDateTime.now().minusDays(5));
        checkout.setDueDate(LocalDateTime.now().plusDays(9));
        checkout.setReturnDate(null);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(checkoutRepository.findActiveCheckout(1L, 1L)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        String result = libraryService.returnItem(1L, 1L);
        
        assertTrue(result.contains("successfully returned"));
        assertTrue(book.isAvailable());
        
        ArgumentCaptor<Checkout> checkoutCaptor = ArgumentCaptor.forClass(Checkout.class);
        verify(checkoutRepository, times(1)).save(checkoutCaptor.capture());
        Checkout savedCheckout = checkoutCaptor.getValue();
        assertNotNull(savedCheckout.getReturnDate());
    }
    
    @Test
    @DisplayName("Should fail to return an item when user does not exist")
    void testReturnItem_UserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnItem(99L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("User not found"));
    }
    
    @Test
    @DisplayName("Should fail to return an item when item does not exist")
    void testReturnItem_ItemNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnItem(1L, 99L)
        );
        
        assertTrue(exception.getMessage().contains("Item not found"));
    }
    
    @Test
    @DisplayName("Should fail to return an item that user has not checked out")
    void testReturnItem_ItemNotCheckedOut() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(checkoutRepository.findActiveCheckout(1L, 1L)).thenReturn(Optional.empty());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> libraryService.returnItem(1L, 1L)
        );
        
        assertTrue(exception.getMessage().contains("has not checked out"));
    }
    
    @Test
    @DisplayName("Should handle multiple checkouts for same user (different item types)")
    void testCheckoutMultipleItems() {
        StandardCheckoutPolicy standardPolicy = new StandardCheckoutPolicy();
        PopularItemCheckoutPolicy popularPolicy = new PopularItemCheckoutPolicy();
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(policyResolver.resolvePolicy(CheckoutPolicyType.STANDARD)).thenReturn(standardPolicy);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        libraryService.checkoutItem(1L, 1L);
        
        when(circulationItemRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(dvd));
        when(policyResolver.resolvePolicy(CheckoutPolicyType.POPULAR_ITEM)).thenReturn(popularPolicy);
        
        libraryService.checkoutItem(1L, 2L);
        
        assertFalse(book.isAvailable());
        assertFalse(dvd.isAvailable());
        verify(checkoutRepository, times(2)).save(any(Checkout.class));
    }
    
    @Test
    @DisplayName("Backward compatibility: checkoutBook delegates to checkoutItem")
    void testCheckoutBook_BackwardCompatibility() {
        StandardCheckoutPolicy policy = new StandardCheckoutPolicy();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(policyResolver.resolvePolicy(CheckoutPolicyType.STANDARD)).thenReturn(policy);
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        String result = libraryService.checkoutBook(1L, 1L);
        
        assertTrue(result.contains("successfully checked out"));
        assertFalse(book.isAvailable());
    }
    
    @Test
    @DisplayName("Backward compatibility: returnBook delegates to returnItem")
    void testReturnBook_BackwardCompatibility() {
        book.setAvailable(false);
        Checkout checkout = new Checkout();
        checkout.setCheckoutId(1L);
        checkout.setUser(user);
        checkout.setItem(book);
        checkout.setCheckoutDate(LocalDateTime.now().minusDays(5));
        checkout.setDueDate(LocalDateTime.now().plusDays(9));
        checkout.setReturnDate(null);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(circulationItemRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(checkoutRepository.findActiveCheckout(1L, 1L)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
        
        String result = libraryService.returnBook(1L, 1L);
        
        assertTrue(result.contains("successfully returned"));
        assertTrue(book.isAvailable());
    }
}
