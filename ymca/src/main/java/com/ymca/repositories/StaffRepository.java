package com.ymca.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ymca.models.Staff;
import com.ymca.models.User;

import jakarta.transaction.Transactional;

// Automatically handle basic queries
@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {

    // user may or may not exist
    Optional<Staff> findByStaffUsername(@Param("username") String username);

    boolean existsByStaffUsername(String StaffUsername);

    Optional<Staff> findByStaffId(int StaffId);

    @Query("SELECT s FROM Staff s")
    List<Staff> findAllStaff();

    @Query("SELECT s FROM Staff s WHERE s.role = 'Instructor'")
    List<Staff> findAllInstructors();

    // assign instructors to classes
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Teaches (class_id, instructor_id) VALUES (:classId, :instructorId)", nativeQuery = true)
    void assignInstructorToClass(@Param("classId") Integer classId, @Param("instructorId") Integer instructorId);

    /* query data for manage staff page */
    // 1. search users by name
    List<Staff> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);

    // 2. update user active status
    @Modifying
    @Query("UPDATE Staff u SET u.accountStatus = :accountStatus WHERE u.staffId = :staffId")
    void updateUserActiveStatus(@Param("staffId") Integer staffId, @Param("accountStatus") String accountStatus);

}
