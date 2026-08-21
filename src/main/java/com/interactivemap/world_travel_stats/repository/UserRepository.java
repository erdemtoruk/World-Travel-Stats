package com.interactivemap.world_travel_stats.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactivemap.world_travel_stats.entity.User;

/**
 * Repository interface for managing User database operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Finds and returns a User entity by its unique username.
     * 
     * @param username The username to search for
     * @return An Optional containing the User if found, or empty if not
     */
    Optional<User> findByUsername(String username);
}

