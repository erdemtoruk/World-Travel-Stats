package com.interactivemap.world_travel_stats.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity class representing the "countries" table in the database.
 * Stores geographical and identification details for each country.
 */
@Entity
@Table(name = "countries")
public class Country {

    @Id
    private String code; // Country Code

    private String name; // Country Name

    private double area; // Area

    private LocalDateTime lastUpdated = LocalDateTime.now();

    public Country() {}

    public Country(String code, String name, double area) {
        this.code = code;
        this.name = name;
        this.area = area;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated() {
        this.lastUpdated = LocalDateTime.now();
    }
}