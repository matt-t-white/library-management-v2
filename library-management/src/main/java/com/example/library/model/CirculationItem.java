package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.example.library.policy.CheckoutPolicyType;

/**
 * Abstract base class for all circulation items in the library system.
 * 
 * Supports polymorphic checkout/return of various item types (Books, DVDs, etc.)
 * Each item has a checkout policy that determines the loan duration.
 */
@Entity
@Table(name = "circulation_items")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "item_type", discriminatorType = DiscriminatorType.STRING)
@NoArgsConstructor
@AllArgsConstructor
public abstract class CirculationItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false)
    private String creator;
    
    @Column(nullable = false)
    private boolean isAvailable = true;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckoutPolicyType checkoutPolicy;
    
    /**
     * Gets the item ID.
     */
    public Long getItemId() {
        return itemId;
    }
    
    /**
     * Sets the item ID.
     */
    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
    
    /**
     * Gets the item title.
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * Sets the item title.
     */
    public void setTitle(String title) {
        this.title = title;
    }
    
    /**
     * Gets the item creator (author, director, etc.).
     */
    public String getCreator() {
        return creator;
    }
    
    /**
     * Sets the item creator.
     */
    public void setCreator(String creator) {
        this.creator = creator;
    }
    
    /**
     * Checks if the item is available for checkout.
     */
    public boolean isAvailable() {
        return isAvailable;
    }
    
    /**
     * Sets the availability status of the item.
     */
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    /**
     * Gets the checkout policy type for this item.
     */
    public CheckoutPolicyType getCheckoutPolicy() {
        return checkoutPolicy;
    }
    
    /**
     * Sets the checkout policy type for this item.
     */
    public void setCheckoutPolicy(CheckoutPolicyType checkoutPolicy) {
        this.checkoutPolicy = checkoutPolicy;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CirculationItem that = (CirculationItem) o;
        return itemId != null && itemId.equals(that.itemId);
    }
    
    @Override
    public int hashCode() {
        return itemId != null ? itemId.hashCode() : 0;
    }
}
