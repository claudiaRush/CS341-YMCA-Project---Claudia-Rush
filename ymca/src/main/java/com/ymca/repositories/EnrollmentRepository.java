/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.ymca.repositories;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ymca.models.Enrollment;
import com.ymca.models.EnrollmentId;
import com.ymca.models.Program;
import com.ymca.models.User;

public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {

    List<Enrollment> findById_ClassId(Integer classId);
    List<Enrollment> findById_UserId(Integer userId);

    int countByProgram_ClassId(Integer classId);

    Enrollment findByUserAndProgram(Optional<User> user, Program program);


    @Query("""
    SELECT COUNT(e) > 0
    FROM Enrollment e
    WHERE e.user.userId = :userId
      AND e.passed = true
      AND e.program.classId = :classId
    """)
    boolean hasPassedPrerequisite(@Param("userId") Integer userId, @Param("classId") Integer classId);


}
