package com.example.library.repository;

import com.example.library.model.CirculationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;

/**
 * Repository interface for CirculationItem entities.
 * 
 * Provides CRUD operations and custom queries for all circulation item types (Books, DVDs, etc.).
 * Includes pessimistic locking to prevent race conditions during concurrent checkouts.
 */
@Repository
public interface CirculationItemRepository extends JpaRepository<CirculationItem, Long> {
    
    /**
     * Retrieves a circulation item by ID with pessimistic write lock.
     * Prevents race conditions by ensuring only one transaction can access the item at a time.
     * 
     * @param id The item ID
     * @return An Optional containing the item if found
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CirculationItem c WHERE c.itemId = :id")
    Optional<CirculationItem> findByIdForUpdate(@Param("id") Long id);
}

