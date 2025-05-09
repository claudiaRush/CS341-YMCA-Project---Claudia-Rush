/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ymca.models.ProgramSession;

import jakarta.transaction.Transactional;

// The Program Session Repository holds the programSession-related queries 
@Repository
public interface ProgramSessionRepository extends JpaRepository<ProgramSession, Integer> {

    @Modifying
    @Transactional
    @Query("UPDATE ProgramSession ps SET ps.sessionName = CONCAT('CANCELLED: ', ps.sessionName) " +
        "WHERE ps.id = :sessionId")
    void markSessionCancelled(@Param("sessionId") Integer sessionId);

    @Query("SELECT ps FROM ProgramSession ps WHERE ps.sessionName NOT LIKE 'CANCELLED:%'")
    List<ProgramSession> findAllNotCancelled();

}
