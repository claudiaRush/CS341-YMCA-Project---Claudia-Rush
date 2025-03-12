package com.ymca.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ymca.models.User;

// Automatically handle basic queries
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    //user may or may not exist
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
