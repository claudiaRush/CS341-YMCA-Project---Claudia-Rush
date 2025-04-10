package com.ymca.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ymca.models.Program;

public interface ProgramRepository extends JpaRepository<Program, Integer> {

    List<Program> findByClassName(String className);

    // cancel a class by creating a cancellation message
    @Modifying
    @Transactional
    @Query("UPDATE Program p SET p.className = CONCAT('CANCELLED: ', p.className), " +
            "p.description = 'Apologies, this class has been cancelled. Check the calendar to register for another time/date!' "
            +
            "WHERE p.id = :classId")
    void cancelClass(@Param("classId") Integer classId);

    @Query("SELECT p from Program p WHERE p.location = :location AND p.classDate = :classDate " +
            "AND p.time = :time")
    List<Program> findConflictingPrograms(@Param("location") String location, @Param("classDate") String classDate, @Param("time") String time);

    @Query("SELECT p FROM Program p WHERE p.classDate >= :currentDate ORDER BY p.classDate ASC")
    List<Program> findUpcomingPrograms(@Param("currentDate") String currentDate);

    @Modifying
    @Transactional
    @Query("DELETE FROM Program p WHERE p.id = :classId")
    void deleteClass(@Param("classId") Integer classId);

    @Query("SELECT p FROM Program p " +
       "JOIN FETCH p.teaches t " +
       "JOIN FETCH t.staff s " + 
       "WHERE p.classId = :classId")
        Optional<Program> findProgramWithInstructor(@Param("classId") Integer classId);

    @Query("SELECT p FROM Program p " +
        "JOIN FETCH p.teaches t " +
        "JOIN FETCH t.staff s " +
        "WHERE s.staffId = :staffId")
        List<Program> findProgramsByInstructor(@Param("staffId") Integer staffId);

@Query("SELECT p FROM Program p JOIN p.enrollments e JOIN e.user u WHERE u.username = :username AND p.classDate > :currentDate")
    List<Program> findUpcomingProgramsForUser(@Param("username") String username, @Param("currentDate") String currentDate);

}
