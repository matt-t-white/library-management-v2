package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "circulation_items")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class CirculationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private boolean available = true;

    // No author here because not every circulation item has an author.

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof CirculationItem other)) {
            return false;
        }

        return itemId != null && itemId.equals(other.itemId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}