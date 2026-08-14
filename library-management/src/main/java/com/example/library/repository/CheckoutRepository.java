package com.example.library.repository;

import com.example.library.model.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Checkout entities.
 * 
 * Provides CRUD operations and custom queries for checkout transactions,
 * including support for tracking active checkouts and overdue items.
 */
@Repository
public interface CheckoutRepository extends JpaRepository<Checkout, Long> {
    
    /**
     * Finds all active checkouts for a specific user.
     * 
     * @param userId The user ID
     * @return List of active checkouts (returnDate is null)
     */
    @Query("SELECT c FROM Checkout c WHERE c.user.userId = :userId AND c.returnDate IS NULL")
    List<Checkout> findActiveCheckoutsByUserId(@Param("userId") Long userId);
    
    /**
     * Finds a specific active checkout for a user and item.
     * 
     * @param userId The user ID
     * @param itemId The item ID
     * @return An Optional containing the active checkout if found
     */
    @Query("SELECT c FROM Checkout c WHERE c.user.userId = :userId AND c.item.itemId = :itemId AND c.returnDate IS NULL")
    Optional<Checkout> findActiveCheckout(@Param("userId") Long userId, @Param("itemId") Long itemId);
    
    /**
     * Finds all overdue checkouts.
     * 
     * @return List of overdue checkouts (returnDate is null and dueDate is before now)
     */
    @Query("SELECT c FROM Checkout c WHERE c.returnDate IS NULL AND c.dueDate < CURRENT_TIMESTAMP")
    List<Checkout> findOverdueCheckouts();
    
    /**
     * Finds all overdue checkouts for a specific user.
     * 
     * @param userId The user ID
     * @return List of overdue checkouts for the user
     */
    @Query("SELECT c FROM Checkout c WHERE c.user.userId = :userId AND c.returnDate IS NULL AND c.dueDate < CURRENT_TIMESTAMP")
    List<Checkout> findOverdueCheckoutsByUserId(@Param("userId") Long userId);
}
