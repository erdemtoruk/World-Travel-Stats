package com.interactivemap.world_travel_stats.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.interactivemap.world_travel_stats.entity.User;
import com.interactivemap.world_travel_stats.repository.UserRepository;

/**
 * Service class responsible for handling user authentication and registration logic.
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user with a unique username and a securely hashed password.
     * 
     * @param username The desired username for registration
     * @param rawPassword The plain-text password provided by the user
     * @return The newly saved User entity
     * @throws RuntimeException if the username is already taken
     */
    public User registerUser(String username, String rawPassword) {
        // Check if the username already exists in the database
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("This user name exist!");
        }

        // Encode the raw password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User newUser = new User(username, encodedPassword);
        return userRepository.save(newUser);
    }

    /**
     * Authenticates a user by verifying their username and matching the raw password against the stored hash.
     * 
     * @param username The username attempting to log in
     * @param rawPassword The plain-text password provided during login
     * @return true if credentials match successfully, false otherwise
     */
    public boolean loginUser(String username, String rawPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Compare the raw password with the encoded database password
            return passwordEncoder.matches(rawPassword, user.getPassword());
        }
        return false;
    }
}
