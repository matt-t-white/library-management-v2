package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a User in the library system.
 * 
 * This class maintains information about a user and tracks the books
 * they currently have checked out from the library.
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
    
    @ManyToMany
    @JoinTable(
        name = "user_books",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "book_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"book_id"})
    )
    private Set<Book> checkedOutBooks = new HashSet<>();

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
     * Gets the list of books currently checked out by the user.
     */
    public Set<Book> getCheckedOutBooks() {
        return checkedOutBooks;
    }
    
    /**
     * Sets the list of books checked out by the user.
     */
    public void setCheckedOutBooks(Set<Book> checkedOutBooks) {
        this.checkedOutBooks = checkedOutBooks;
    }
    
    /**
     * Adds a book to the user's checked-out list.
     */
    public void addBook(Book book) {
        this.checkedOutBooks.add(book);
    }
    
    /**
     * Removes a book from the user's checked-out list.
     */
    public void removeBook(Book book) {
        this.checkedOutBooks.remove(book);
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
