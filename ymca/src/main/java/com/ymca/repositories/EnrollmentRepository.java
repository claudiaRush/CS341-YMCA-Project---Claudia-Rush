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

    int countByProgram_ClassId(Integer classId);

    @Query("""
    SELECT COUNT(e) > 0
    FROM Enrollment e
    WHERE e.user.userId = :userId
      AND e.passed = true
      AND e.program.classId = :classId
    """)
    boolean hasPassedPrerequisite(@Param("userId") Integer userId, @Param("classId") Integer classId);

    @Query("SELECT e FROM Enrollment e WHERE e.user.userId = :userId AND e.program.classId = :classId AND (e.dependent.dependentId = :dependentId OR :dependentId IS NULL)")
    Optional<Enrollment> findByUserIdAndClassIdAndOptionalDependentId(
    @Param("userId") Integer userId, 
    @Param("classId") Integer classId, 
    @Param("dependentId") Integer dependentId);

    @Query("SELECT e FROM Enrollment e WHERE e.user.userId = :userId AND e.program.classId = :classId AND e.dependent IS NULL")
    List<Enrollment> findEnrollmentsByUserIdAndClassId(@Param("userId") Integer userId, @Param("classId") Integer classId);

    List<Enrollment> findByProgram_ClassIdAndUser_UserIdOrDependent_DependentIdIn(
      Integer classId, Integer userId, List<Integer> dependentIds
    );

    List<Enrollment> findByProgram_ClassId(Integer classId);

}
