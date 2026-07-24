package com.interactivemap.world_travel_stats.service;

import com.interactivemap.world_travel_stats.entity.User;
import com.interactivemap.world_travel_stats.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/*
 *  Service class for handling User authentication and registration
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registration
    public User registerUser(String username, String rawPassword) {
        // Check User Name
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("This user name exist!");
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User newUser = new User(username, encodedPassword);
        return userRepository.save(newUser);
    }

    // Login
    public boolean loginUser(String username, String rawPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Check password
            return passwordEncoder.matches(rawPassword, user.getPassword());
        }
        return false;
    }
}
