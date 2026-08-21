package com.interactivemap.world_travel_stats.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.interactivemap.world_travel_stats.entity.Country;

/**
 * Repository interface for managing Country database operations.
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, String> {
    /**
     * Finds and returns a Country entity by its unique country code.
     * 
     * @param code The unique country code
     * @return An Optional containing the Country if found, or empty if not
     */
    Optional<Country> findByCode(String code);

    /**
     * Calculates and returns the total surface area of all countries in the database.
     * 
     * @return Total surface area
     */
    @Query("SELECT SUM(c.area) FROM Country c")
    long getTotalArea();
}