/* CONTRIBUTORS: Claudia Rush, rayana gottschall*/
package com.ymca.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ymca.models.Enrollment;

// The Enrollment Repository holds the enrollment-related queries 
public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

  int countByProgram_ClassId(Integer classId);

  List<Enrollment> findByProgram_ClassId(Integer classId);

  List<Enrollment> findByUser_UserId(Integer userId);
  List<Enrollment> findByDependent_DependentId(Integer dependentId);

  // For user enrollment (no dependent)
  List<Enrollment> findByUser_UserIdAndProgram_ClassIdAndDependentIsNull(Integer userId, Integer classId);

  // For dependent enrollment
  List<Enrollment> findByDependent_DependentIdAndProgram_ClassId(Integer dependentId, Integer classId);

  List<Enrollment> findByUser_UserIdAndDependentIsNullAndProgram_ProgramSession_SessionId(Integer userId, Integer sessionId);

  List<Enrollment> findByDependent_DependentIdAndProgram_ProgramSession_SessionId(Integer dependentId, Integer sessionId);

  void deleteByDependent_DependentId(Integer dependentId);

  void deleteByUser_UserId(Integer userId);

  @Query("""
      SELECT COUNT(e) > 0
      FROM Enrollment e
      WHERE e.user.userId = :userId
        AND e.passed = true
        AND e.program.className = (
          SELECT p.prerequisites FROM Program p WHERE p.classId = :classId
      )
      """)
  boolean hasUserPassedPrerequisite(@Param("userId") Integer userId, @Param("classId") Integer classId);

  @Query("""
      SELECT COUNT(e) > 0
      FROM Enrollment e
      WHERE e.dependent.dependentId = :dependentId
        AND e.passed = true
        AND e.program.className = (
          SELECT p.prerequisites FROM Program p WHERE p.classId = :classId
        )
      """)
  boolean hasDependentPassedPrerequisite(@Param("dependentId") Integer dependentId, @Param("classId") Integer classId);

  @Query("SELECT e FROM Enrollment e WHERE e.user.userId = :userId AND e.program.classId = :classId AND e.dependent IS NULL")
  List<Enrollment> findEnrollmentsByUserIdAndClassId(@Param("userId") Integer userId,
      @Param("classId") Integer classId);

}
