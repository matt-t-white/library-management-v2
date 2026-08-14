package com.example.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Entity representing a DVD in the library system.
 * 
 * Extends CirculationItem to support polymorphic checkout/return operations.
 * Inherits common fields (title, creator/director, isAvailable, checkoutPolicy)
 * and can store DVD-specific attributes.
 */
@Entity
@DiscriminatorValue("DVD")
@NoArgsConstructor
@AllArgsConstructor
public class DVD extends CirculationItem {
    
    @Column
    private Integer runtime; // Duration in minutes
    
    @Column
    private String genre;
    
    /**
     * Gets the DVD runtime in minutes.
     */
    public Integer getRuntime() {
        return runtime;
    }
    
    /**
     * Sets the DVD runtime in minutes.
     */
    public void setRuntime(Integer runtime) {
        this.runtime = runtime;
    }
    
    /**
     * Gets the DVD genre.
     */
    public String getGenre() {
        return genre;
    }
    
    /**
     * Sets the DVD genre.
     */
    public void setGenre(String genre) {
        this.genre = genre;
    }
    
    /**
     * Gets the DVD director (inherited from CirculationItem as creator).
     * Convenience method for DVD-specific terminology.
     */
    public String getDirector() {
        return getCreator();
    }
    
    /**
     * Sets the DVD director (inherited from CirculationItem as creator).
     * Convenience method for DVD-specific terminology.
     */
    public void setDirector(String director) {
        setCreator(director);
    }
}
