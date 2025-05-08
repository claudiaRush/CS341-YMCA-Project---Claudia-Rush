package com.ymca.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
        @Query(value = """
                        SELECT u.*
                        FROM user u
                        JOIN enrollment e ON u.UserId = e.UserId
                        JOIN class c ON e.ClassId = c.ClassId
                        WHERE u.UserId = :userId
                        AND c.Date = :classDate
                        AND c.Time = :startTime
                        AND c.ClassName NOT LIKE 'CANCELLED:%'
                        """, nativeQuery = true)
        List<User> findConflictingClassesForUser(@Param("userId") Integer userId,
                        @Param("classDate") String classDate,
                        @Param("startTime") String startTime);

        @Query(value = """
                        SELECT e.*
                        FROM enrollment e
                        WHERE e.UserId = :userId
                        AND e.classId = :classId
                        """, nativeQuery = true)
        boolean findPreviousEnrollment(
                        @Param("userId") Integer userId,
                        @Param("classId") Integer classId);

        // add dependents
        @Modifying
        @Query(value = "INSERT INTO dependent (firstName, lastName, birthdate, userId) VALUES (:firstName, :lastname, :birthdate, :userId)", nativeQuery = true)
        void addDependent(
                        @Param("firstName") String firstName,
                        @Param("lastName") String lastName,
                        @Param("birthdate") LocalDate birthdate,
                        @Param("userId") Integer userId);

        /* query data for manage users page */
        // 1. search users by name
        List<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);

        // 2. ppdate user active status
        @Modifying
        @Query("UPDATE User u SET u.accountStatus = :accountStatus WHERE u.userId = :userId")
        void updateUserActiveStatus(@Param("userId") Integer userId, @Param("accountStatus") String accountStatus);

        // class enrollments display
        // @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.enrollments e LEFT JOIN FETCH e.session")
        // List<User> findAllWithEnrollments();

        @Query(value = """
                SELECT u.*, e.*, p.*
                FROM user u
                LEFT JOIN enrollment e ON u.UserId = e.Userid
                LEFT JOIN class p ON e.Classid = p.ClassId
                WHERE u.firstName LIKE %:search% OR u.lastName LIKE %:search%
                """, nativeQuery = true)
        List<User> findAllWithEnrollments(@Param("search") String search);


}
