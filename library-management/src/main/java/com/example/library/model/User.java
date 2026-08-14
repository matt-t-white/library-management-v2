package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a User in the library system.
 * <p>
 * This class maintains information about a user and tracks the books
 * they currently have checked out from the library.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false)
    private String name;

    /**
     * -- GETTER --
     * Gets the list of books currently checked out by the user.
     */
    @ManyToMany
    @JoinTable(
            name = "user_items",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "item_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"item_id"})
    )
    private Set<CirculationItem> checkedOutItems = new HashSet<>();

    /**
     * Adds a book to the user's checked-out list.
     */
    public void addItem(CirculationItem item) {
        this.checkedOutItems.add(item);
    }

    /**
     * Removes a book from the user's checked-out list.
     */
    public void removeItem(CirculationItem item) {
        this.checkedOutItems.remove(item);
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
