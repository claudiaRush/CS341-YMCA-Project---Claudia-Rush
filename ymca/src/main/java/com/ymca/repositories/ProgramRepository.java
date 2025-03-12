package com.ymca.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ymca.models.Program;

public interface ProgramRepository extends JpaRepository<Program, Integer> {

    List<Program> findByClassName(String className);
}
