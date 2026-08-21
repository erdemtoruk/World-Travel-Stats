package com.interactivemap.world_travel_stats.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.interactivemap.world_travel_stats.entity.Country;
import com.interactivemap.world_travel_stats.entity.User;
import com.interactivemap.world_travel_stats.repository.CountryRepository;
import com.interactivemap.world_travel_stats.repository.UserRepository;
import com.interactivemap.world_travel_stats.controller.UserCountryController.StatsResponse;

/**
 * Service class responsible for handling the core business logic of the application.
 */
@Service
public class UserCountryService {
    private final UserRepository userRepository;
    private final CountryRepository countryRepository;

    // Constructor-based dependency injection
    public UserCountryService(UserRepository userRepository, CountryRepository countryRepository){
        this.userRepository = userRepository;
        this.countryRepository = countryRepository;
    }

    /**
     * Calculates and returns travel statistics for a specific user,
     * including visited country count, total world countries, exploration percentages,
     * and surface area coverage ratios.
     * 
     * @param username The username whose statistics are requested
     * @return StatsResponse containing calculated numerical and percentage data
     */
    public StatsResponse getUserStats(String username){
        Optional<User> userOpt = this.userRepository.findByUsername(username);
    
        if(userOpt.isPresent()){
            User currentUser = userOpt.get();
            Set<Country> visitedCountries = currentUser.getVisitedCountries();

            // Calculate country count and percentage
            long totalCountry = this.countryRepository.count();
            double percentageNum = (totalCountry > 0) ? ((double) visitedCountries.size() / totalCountry) * 100 : 0;

            // Calculate country area and percentage
            long visitedArea = 0;
            if (visitedCountries != null) {
                for (Country country : visitedCountries) {
                    visitedArea += country.getArea();
                }
            }
            long totalArea = this.countryRepository.getTotalArea();
            double percentageArea = (totalArea > 0) ? ((double) visitedArea / totalArea) * 100 : 0;

            return new StatsResponse(visitedCountries.size(), totalCountry, percentageNum, visitedArea, totalArea, percentageArea);
        }
        throw new RuntimeException("User not found: " + username);
    }

    /**
     * Retrieves the set of countries visited by a specific user.
     * 
     * @param username The username whose visited countries are requested
     * @return A Set of Country entities
     */
    public Set<Country> getUserCountries(String username){
        Optional<User> userOpt = this.userRepository.findByUsername(username);

        if(userOpt.isPresent()){
            User currentUser = userOpt.get();
            Set<Country> visitedCountries = currentUser.getVisitedCountries();

            return visitedCountries;
        }
        throw new RuntimeException("User not found: " + username);
    }

    /**
     * Adds a specified country to a user's list of visited countries and saves changes to the database.
     * 
     * @param username The username performing the action
     * @param countryCode The unique code of the country to be added
     */
    public void addCountry(String username, String countryCode){
        Optional<User> userOpt = this.userRepository.findByUsername(username);
        Optional<Country> countryOpt = this.countryRepository.findByCode(countryCode);

        if(!userOpt.isPresent()){
            throw new RuntimeException("User not found: " + username);
        }

        if(!countryOpt.isPresent()){
            throw new RuntimeException("Country not found: " + countryCode);
        }

        User currentUser = userOpt.get();
        Set<Country> visitedCountries = currentUser.getVisitedCountries();

        Country currentCountry = countryOpt.get();
        visitedCountries.add(currentCountry);

        this.userRepository.save(currentUser);
        
    }

    /**
     * Removes a specified country from a user's list of visited countries and saves changes to the database.
     * 
     * @param username The username performing the action
     * @param countryCode The unique code of the country to be removed
     */
    public void removeCountry(String username, String countryCode){
        Optional<User> userOpt = this.userRepository.findByUsername(username);
        Optional<Country> countryOpt = this.countryRepository.findByCode(countryCode);

        if(!userOpt.isPresent()){
            throw new RuntimeException("User not found: " + username);
        }

        if(!countryOpt.isPresent()){
            throw new RuntimeException("Country not found: " + countryCode);
        }

        User currentUser = userOpt.get();
        Set<Country> visitedCountries = currentUser.getVisitedCountries();

        Country currentCountry = countryOpt.get();
        visitedCountries.remove(currentCountry);

        this.userRepository.save(currentUser);
    }
}
