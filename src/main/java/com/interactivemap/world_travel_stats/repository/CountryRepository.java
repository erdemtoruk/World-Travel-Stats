package com.interactivemap.world_travel_stats.repository;

import com.interactivemap.world_travel_stats.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryRepository extends JpaRepository<Country, String> {
}