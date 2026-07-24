package com.interactivemap.world_travel_stats.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.interactivemap.world_travel_stats.entity.Country;
import com.interactivemap.world_travel_stats.entity.User;
import com.interactivemap.world_travel_stats.repository.UserRepository;
import com.interactivemap.world_travel_stats.repository.CountryRepository;

/*
 *  Service class for handling main logic of website
 */
@Service
public class UserCountryService {
    private final UserRepository userRepository;
    private final CountryRepository countryRepository;

    public UserCountryService(UserRepository userRepository, CountryRepository countryRepository){
        this.userRepository = userRepository;
        this.countryRepository = countryRepository;
    }

    public void addCountry(String username, String countryCode){
        Optional<User> userOpt = this.userRepository.findByUsername(username);
        Optional<Country> countryOpt = this.countryRepository.findByCode(countryCode);

        if(userOpt.isPresent() && countryOpt.isPresent()){
            User currentUser = userOpt.get();
            Set<Country> visitedCountries = currentUser.getVisitedCountries();

            Country currentCountry = countryOpt.get();
            visitedCountries.add(currentCountry);

            this.userRepository.save(currentUser);
        }
    }

    public void removeCountry(String username, String countryCode){
        Optional<User> userOpt = this.userRepository.findByUsername(username);
        Optional<Country> countryOpt = this.countryRepository.findByCode(countryCode);

        if(userOpt.isPresent() && countryOpt.isPresent()){
            User currentUser = userOpt.get();
            Set<Country> visitedCountries = currentUser.getVisitedCountries();

            Country currentCountry = countryOpt.get();
            visitedCountries.remove(currentCountry);

            this.userRepository.save(currentUser);
        }
    }
}
