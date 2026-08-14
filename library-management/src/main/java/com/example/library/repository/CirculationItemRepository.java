package com.example.library.repository;

import com.example.library.model.CirculationItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CirculationItemRepository extends JpaRepository<CirculationItem, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CirculationItem c WHERE c.itemId = :id")
    Optional<CirculationItem> findByIdForUpdate(@Param("id") Long id);
}