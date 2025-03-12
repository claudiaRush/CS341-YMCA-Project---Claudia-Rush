package com.ymca.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ymca.models.Program;
import com.ymca.models.User;


// Automatically handle basic queries
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    //user may or may not exist
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<User> findByUserId(int userId);

    //get the schedule by user id
    @Query("SELECT c " +
                     "FROM class c " +
                     "JOIN enrollment e ON c.ClassId = e.ClassId " +
                     "WHERE e.UserId = ?")
    List<Program> getUserSchedule(int userId);

    
}
