package com.ymca.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ymca.models.Program;
import com.ymca.models.ProgramSession;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProgramSessionRepository extends JpaRepository<ProgramSession, Integer> {


  
}
