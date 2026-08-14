package com.example.library.repository;

import com.example.library.model.DVD;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for DVD entities.
 * 
 * Provides CRUD operations for DVD circulation items.
 */
@Repository
public interface DVDRepository extends JpaRepository<DVD, Long> {
}
