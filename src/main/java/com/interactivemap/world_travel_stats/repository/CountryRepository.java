package com.interactivemap.world_travel_stats.repository;

import com.interactivemap.world_travel_stats.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*
 *  Repository interface for Country table in database
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, String> {
    /*
     *  Finds and returns a country object in Country table with given code
     *  If the country does not exist return null
     */
    Optional<Country> findByCode(String code);
}