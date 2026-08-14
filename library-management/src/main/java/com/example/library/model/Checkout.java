package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity representing a checkout transaction in the library system.
 * 
 * Tracks when an item was checked out, its due date, and when it was returned.
 * Replaces the simple many-to-many relationship to provide full lifecycle tracking.
 */
@Entity
@Table(name = "checkouts")
@NoArgsConstructor
@AllArgsConstructor
public class Checkout {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long checkoutId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private CirculationItem item;
    
    @Column(nullable = false)
    private LocalDateTime checkoutDate;
    
    @Column(nullable = false)
    private LocalDateTime dueDate;
    
    @Column
    private LocalDateTime returnDate;
    
    /**
     * Gets the checkout ID.
     */
    public Long getCheckoutId() {
        return checkoutId;
    }
    
    /**
     * Sets the checkout ID.
     */
    public void setCheckoutId(Long checkoutId) {
        this.checkoutId = checkoutId;
    }
    
    /**
     * Gets the user who checked out the item.
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Sets the user who checked out the item.
     */
    public void setUser(User user) {
        this.user = user;
    }
    
    /**
     * Gets the item that was checked out.
     */
    public CirculationItem getItem() {
        return item;
    }
    
    /**
     * Sets the item that was checked out.
     */
    public void setItem(CirculationItem item) {
        this.item = item;
    }
    
    /**
     * Gets the date/time when the item was checked out.
     */
    public LocalDateTime getCheckoutDate() {
        return checkoutDate;
    }
    
    /**
     * Sets the date/time when the item was checked out.
     */
    public void setCheckoutDate(LocalDateTime checkoutDate) {
        this.checkoutDate = checkoutDate;
    }
    
    /**
     * Gets the date/time when the item is due to be returned.
     */
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    
    /**
     * Sets the date/time when the item is due to be returned.
     */
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
    
    /**
     * Gets the date/time when the item was returned, or null if not yet returned.
     */
    public LocalDateTime getReturnDate() {
        return returnDate;
    }
    
    /**
     * Sets the date/time when the item was returned.
     */
    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }
    
    /**
     * Checks if this checkout is currently active (item not returned).
     */
    public boolean isActive() {
        return returnDate == null;
    }
    
    /**
     * Checks if this checkout is overdue.
     */
    public boolean isOverdue() {
        return isActive() && LocalDateTime.now().isAfter(dueDate);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Checkout checkout = (Checkout) o;
        return checkoutId != null && checkoutId.equals(checkout.checkoutId);
    }
    
    @Override
    public int hashCode() {
        return checkoutId != null ? checkoutId.hashCode() : 0;
    }
}
