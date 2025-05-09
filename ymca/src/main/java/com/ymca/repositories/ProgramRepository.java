/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ymca.models.Program;
import com.ymca.models.ProgramSession;

// The Program Repository holds the program-related queries 
public interface ProgramRepository extends JpaRepository<Program, Integer> {

        List<Program> findByClassName(String className);

        List<Program> findByClassNameContainingIgnoreCase(String query);

        Program findByClassId(Integer classId);

        List<Program> findByProgramSession_SessionId(Integer sessionId);

        // Cancel a class by appending CANCELLED: to the className
        @Modifying
        @Transactional
        @Query("UPDATE Program p SET p.className = CONCAT('CANCELLED: ', p.className), " +
                        "p.description = 'Apologies, this class has been cancelled.' "
                        +
                        "WHERE p.id = :classId")
        void cancelClass(@Param("classId") Integer classId);

        @Query("SELECT p from Program p WHERE p.location = :location AND p.classDate = :classDate " +
                        "AND p.time = :time AND p.className NOT LIKE 'CANCELLED%'")
        List<Program> findConflictingPrograms(@Param("location") String location, @Param("classDate") String classDate,
                        @Param("time") String time);

        @Query("SELECT p FROM Program p WHERE p.className NOT LIKE 'CANCELLED%' AND p.classDate >= :currentDate ORDER BY p.classDate ASC")
        List<Program> findUpcomingPrograms(@Param("currentDate") String currentDate);

        @Query("SELECT p FROM Program p " +
                        "JOIN FETCH p.teaches t " +
                        "JOIN FETCH t.staff s " +
                        "WHERE p.classId = :classId " +
                        "AND p.className NOT LIKE 'CANCELLED%'")
        Optional<Program> findProgramWithInstructor(@Param("classId") Integer classId);

        @Query("SELECT p FROM Program p " +
                        "JOIN FETCH p.teaches t " +
                        "JOIN FETCH t.staff s " +
                        "WHERE s.staffId = :staffId " +
                        "AND p.className NOT LIKE 'CANCELLED%'")
        List<Program> findProgramsByInstructor(@Param("staffId") Integer staffId);

        @Query("""
                SELECT p FROM Program p
                    WHERE p.className NOT LIKE 'CANCELLED%'
                        AND p.classDate >= :currentDate
                        AND EXISTS (
                            SELECT 1 FROM Enrollment e
                            WHERE e.program = p AND e.user.userId = :userId
                        )
                """)
        List<Program> findUpcomingProgramsForUser(@Param("userId") Integer userId,
                        @Param("currentDate") String currentDate);

        @Query("""
                SELECT p FROM Program p
                    WHERE p.className NOT LIKE 'CANCELLED%'
                    AND p.classDate >= :currentDate
                    AND EXISTS (
                    SELECT 1 FROM Enrollment e
                    WHERE e.program = p AND e.dependent.dependentId = :dependentId
                    )
                """)
        List<Program> findUpcomingProgramsForDependent(@Param("dependentId") Integer dependentId,
                        @Param("currentDate") String currentDate);

        @Query("""
            SELECT p FROM Program p
            WHERE p.className LIKE 'CANCELLED%'
            AND EXISTS (
                SELECT 1 FROM Enrollment e
                WHERE e.program = p
                AND e.user.userId = :userId
            )
        """)
        List<Program> findCancelledProgramsByUser(@Param("userId") Integer userId);


        @Query("""
            SELECT p FROM Program p
            WHERE p.className LIKE 'CANCELLED%'
            AND EXISTS (
                SELECT 1 FROM Enrollment e
                WHERE e.program = p
                AND e.dependent.user.userId = :userId
            )
        """)
        List<Program> findCancelledProgramsByDependent(@Param("userId") Integer userId);


        List<Program> findByProgramSession(ProgramSession session);

        @Query("""
                            SELECT DISTINCT e.user.firstName, e.user.lastName
                            FROM Enrollment e
                            WHERE e.program.classDate BETWEEN :startDate AND :endDate
                        """)
        Set<Object[]> findUserNamesEnrolledBetween(@Param("startDate") String startDate,
                @Param("endDate") String endDate);

         // Names of dependents enrolled in programs between the start and end date
         @Query("""
            SELECT DISTINCT e.dependent.firstName, e.dependent.lastName
                FROM Enrollment e
                WHERE e.program.classDate BETWEEN :startDate AND :endDate
            """)
            Set<Object[]> findDependentsEnrolledBetween(@Param("startDate") String startDate,
                    @Param("endDate") String endDate);

        // Count number of programs added to the schedule between start and end date
        @Query("""
            SELECT COUNT(p)
            FROM Program p
            WHERE p.classDate BETWEEN :startDate AND :endDate
        """)
        long countProgramsHeldBetween(@Param("startDate") String startDate,
                                    @Param("endDate") String endDate);

}
