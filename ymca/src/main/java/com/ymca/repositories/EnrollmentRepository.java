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

    Optional<Enrollment> findById_UserIdAndProgram_ClassId(Integer userId, Integer classId);

    int countByProgram_ClassId(Integer classId);

    @Query("""
    SELECT COUNT(e) > 0
    FROM Enrollment e
    WHERE e.id.userId = :userId
      AND e.passed = true
      AND e.program.classId = :classId
    """)
    boolean hasPassedPrerequisite(@Param("userId") Integer userId, @Param("classId") Integer classId);

}
