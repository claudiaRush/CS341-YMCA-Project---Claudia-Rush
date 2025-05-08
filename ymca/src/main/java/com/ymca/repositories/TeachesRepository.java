/* CONTRIBUTORS: Claudia Rush */
package com.ymca.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ymca.models.Teaches;
import com.ymca.models.TeachesId;

// The Teaches Repository holds the teaches-related queries 
@Repository
public interface TeachesRepository extends JpaRepository<Teaches, TeachesId> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO teaches (classId, instructorId) VALUES (:classId, :instructorId)", nativeQuery = true)
    void insertTeaching(@Param("classId") int classId, @Param("instructorId") int instructorId);

    public List<Teaches> findById_ClassId(Integer classId);
}

