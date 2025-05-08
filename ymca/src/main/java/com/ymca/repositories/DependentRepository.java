/* CONTRIBUTORS: Claudia Rush */
package com.ymca.repositories;

import com.ymca.models.Dependent;
import com.ymca.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// The Dependent Repository holds the dependent-related queries 
// All the repositories provide standard CRUD operations via JpaRepository, as well as some custom queries
public interface DependentRepository extends JpaRepository<Dependent, Integer> {

    // Fetch all dependents for a specific user
    List<Dependent> findByUser(User user);

    List<Dependent> findByUser_UserId(Integer userId);

    @Query(value = """
                        SELECT d.*
                        FROM dependent d
                        JOIN enrollment e ON d.DependentId = e.DependentId
                        JOIN class c ON e.ClassId = c.ClassId
                        WHERE d.DependentId = :dependentId
                        AND c.Date = :classDate
                        AND c.Time = :startTime
                        AND c.ClassName NOT LIKE 'CANCELLED:%'
                        """, nativeQuery = true)
        List<Dependent> findConflictingClassesForDependent(@Param("dependentId") Integer dependentId,
                        @Param("classDate") String classDate,
                        @Param("startTime") String startTime);

}
