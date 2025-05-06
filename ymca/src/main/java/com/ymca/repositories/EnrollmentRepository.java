package com.ymca.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ymca.models.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

  int countByProgram_ClassId(Integer classId);

  List<Enrollment> findByProgram_ClassId(Integer classId);

  // For user enrollment (no dependent)
  List<Enrollment> findByUser_UserIdAndProgram_ClassIdAndDependentIsNull(Integer userId, Integer classId);

    // For dependent enrollment
    List<Enrollment> findByDependent_DependentIdAndProgram_ClassId(Integer dependentId, Integer classId);

    List<Enrollment> findByUser_UserIdAndDependentIsNullAndProgram_ProgramSession_SessionId(Integer userId, Integer sessionId);

    List<Enrollment> findByDependent_DependentIdAndProgram_ProgramSession_SessionId(Integer dependentId, Integer sessionId);


  // Custom queries
  @Query("""
      SELECT COUNT(e) > 0
      FROM Enrollment e
      WHERE e.user.userId = :userId
        AND e.passed = true
        AND e.program.classId = :classId
      """)
  boolean hasUserPassedPrerequisite(@Param("userId") Integer userId, @Param("classId") Integer classId);

  @Query("""
      SELECT COUNT(e) > 0
      FROM Enrollment e
      WHERE e.dependent.dependentId = :dependentId
        AND e.passed = true
        AND e.program.classId = :classId
      """)
  boolean hasDependentPassedPrerequisite(@Param("dependentId") Integer dependentId, @Param("classId") Integer classId);

  @Query("SELECT e FROM Enrollment e WHERE e.user.userId = :userId AND e.program.classId = :classId AND e.dependent IS NULL")
  List<Enrollment> findEnrollmentsByUserIdAndClassId(@Param("userId") Integer userId,
      @Param("classId") Integer classId);
  // TO-DO: something wrond with 'Program' it doesnt like
  // for report data
  // @Query("""
  //        SELECT e.user.firstName, e.user.lastName
  //        FROM Enrollment e
  //        JOIN e.Program c
  //        WHERE c.startDate >= :cutoffDate
  //          AND e.user IS NOT NULL
  //    """)
  //List<Object[]> findUserNamesEnrolledSince(@Param("cutoffDate") LocalDate cutoffDate);
}
