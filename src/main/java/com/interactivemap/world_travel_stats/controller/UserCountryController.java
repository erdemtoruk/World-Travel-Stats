package com.interactivemap.world_travel_stats.controller;

import java.util.Set;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

import com.interactivemap.world_travel_stats.entity.Country;
import com.interactivemap.world_travel_stats.service.UserCountryService;


/**
 * Controller class responsible for handling incoming HTTP requests 
 * related to user statistics, visited countries, and map interactions.
 */
@RestController
@RequestMapping("/api")
public class UserCountryController {
    private final UserCountryService userCountryService;

    public UserCountryController(UserCountryService userCountryService){
        this.userCountryService = userCountryService;
    }

    /**
     * Endpoint to fetch calculated travel statistics for a specific user.
     * 
     * @param username The username whose statistics are requested
     * @return ResponseEntity containing StatsResponse object or error message
     */
    @GetMapping("/userstats/{username}")
    public ResponseEntity<?> getUserStats(@PathVariable String username){
        try {
            StatsResponse stats = userCountryService.getUserStats(username);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint to fetch all countries visited by a specific user.
     * 
     * @param username The username whose visited countries list is requested
     * @return ResponseEntity containing a set of Country entities or error message
     */
    @GetMapping("/country/{username}")
    public ResponseEntity<?> getUserCountries(@PathVariable String username) {
        try {
            Set<Country> countries = userCountryService.getUserCountries(username);
            return ResponseEntity.ok(countries);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint to add a clicked country to a user's visited list.
     * 
     * @param request DTO containing the username and country code
     * @return ResponseEntity with success message or error message
     */
    @PostMapping("/country/add")
    public ResponseEntity<String> addCountry(@RequestBody CountryRequest request){
        try {
            userCountryService.addCountry(request.getUsername(), request.getCode());
            return ResponseEntity.ok(request.getCode() + " added successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint to remove a country from a user's visited list.
     * 
     * @param request DTO containing the username and country code
     * @return ResponseEntity with success message or error message
     */
    @PostMapping("/country/remove")
    public ResponseEntity<String> removeCountry(@RequestBody CountryRequest request){
        try {
            userCountryService.removeCountry(request.getUsername(), request.getCode());
            return ResponseEntity.ok(request.getCode() + " removed successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Data Transfer Object for capturing incoming add/remove country requests.
     */
    public static class CountryRequest {
        private String username;
        private String code;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
    }

    /**
     * Data Transfer Object for returning calculated statistical data back to the frontend.
     */
    public static class StatsResponse{
        private long visitedNum;
        private long totalNum;
        private double percentageNum;

        private long visitedArea;
        private long totalArea;
        private double percentageArea;

        public StatsResponse(long vNum, long tNum, double pNum, long vArea, long tArea, double pArea) {
            this.visitedNum = vNum;
            this.totalNum = tNum;
            this.percentageNum = pNum;
            this.visitedArea = vArea;
            this.totalArea = tArea;
            this.percentageArea = pArea;
        }

        public long getVisitedNum() { return visitedNum; }
        public long getTotalNum() { return totalNum; }
        public double getPercentageNum() { return percentageNum; }
        public long getVisitedArea() { return visitedArea; }
        public long getTotalArea() { return totalArea; }
        public double getPercentageArea() { return percentageArea; }
    }
}
