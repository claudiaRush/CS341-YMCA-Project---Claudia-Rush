package com.ymca.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ymca.models.Program;
import com.ymca.models.User;

// Automatically handle basic queries
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // user may or may not exist
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<User> findByUserId(int userId);

    // get the schedule by user id
    @Query(value = "SELECT p.* FROM class p " +
            "JOIN enrollment e ON p.ClassId = e.ClassId " +
            "WHERE e.UserId = :userId", nativeQuery = true)
    List<Program> getUserSchedule(@Param("userId") int userId);

    // disallow class registrations with time conflicts
    @Query("SELECT u FROM User u JOIN u.classes c WHERE u.id = :userId " +
            "AND ((:startTime BETWEEN c.startTime AND c.endTime) OR " +
            "(:endTime BETWEEN c.startTime AND c.endTime) OR " +
            "(c.startTime BETWEEN :startTime AND :endTime))")
    List<User> findConflictingClassesForUser(@Param("userId") Integer userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

}
