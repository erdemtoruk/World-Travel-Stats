package com.interactivemap.world_travel_stats.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interactivemap.world_travel_stats.service.UserCountryService;

/*
 *  Controller class for handling main logic of website
 */
@RestController
@RequestMapping("/api/country")
public class UserCountryController {
    private final UserCountryService userCountryService;

    public UserCountryController(UserCountryService userCountryService){
        this.userCountryService = userCountryService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addCountry(@RequestBody CountryRequest request){
        try {
            userCountryService.addCountry(request.getUsername(), request.getCode());
            return ResponseEntity.ok("Country added successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/remove")
    public ResponseEntity<String> removeCountry(@RequestBody CountryRequest request){
        try {
            userCountryService.removeCountry(request.getUsername(), request.getCode());
            return ResponseEntity.ok("Country removed successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DTO for capturing incoming requests.
    public static class CountryRequest {
        private String username;
        private String code;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}
