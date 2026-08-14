package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a User in the library system.
 * 
 * This class maintains information about a user and tracks the checkouts
 * they have made from the library.
 */
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false)
    private String name;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Checkout> checkouts = new HashSet<>();

    /**
     * Gets the user ID.
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID.
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the user's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's name.
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets all checkouts for this user (active and returned).
     */
    public Set<Checkout> getCheckouts() {
        return checkouts;
    }
    
    /**
     * Sets the checkouts for this user.
     */
    public void setCheckouts(Set<Checkout> checkouts) {
        this.checkouts = checkouts;
    }
    
    /**
     * Adds a checkout to this user's history.
     */
    public void addCheckout(Checkout checkout) {
        checkouts.add(checkout);
        checkout.setUser(this);
    }
    
    /**
     * Removes a checkout from this user's history.
     */
    public void removeCheckout(Checkout checkout) {
        checkouts.remove(checkout);
        checkout.setUser(null);
    }
    
    /**
     * Gets the books currently checked out by this user (convenience method for backward compatibility).
     * This returns the items from active checkouts.
     */
    public Set<CirculationItem> getCheckedOutBooks() {
        Set<CirculationItem> items = new HashSet<>();
        for (Checkout checkout : checkouts) {
            if (checkout.isActive()) {
                items.add(checkout.getItem());
            }
        }
        return items;
    }
    
    /**
     * Override equals to use userId only (standard JPA practice).
     * This ensures Users are properly identified regardless of other field values.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return userId != null && userId.equals(user.userId);
    }
    
    /**
     * Override hashCode to use userId only (standard JPA practice).
     * Must be consistent with equals() implementation.
     */
    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }
}
