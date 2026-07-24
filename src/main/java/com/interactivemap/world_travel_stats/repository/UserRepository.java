package com.interactivemap.world_travel_stats.repository;

import com.interactivemap.world_travel_stats.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*
 *  Repository interface for User table in database
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /*
     *  Finds and returns a user object in User table with given username
     *  If the user does not exist return null
     */
    Optional<User> findByUsername(String username);
}

