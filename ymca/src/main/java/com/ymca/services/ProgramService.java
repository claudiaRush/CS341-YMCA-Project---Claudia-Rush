package com.ymca.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.models.Program;
import com.ymca.repositories.ProgramRepository;

@Service
public class ProgramService {

    @Autowired
    private ProgramRepository programRepository;

    // Get a program by ID
    public Program getProgram(int classId) {
        return programRepository.findById(classId).orElse(null);
    }

    // Get all programs
    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    //need to check some more logic here later
    public void createProgram(Program program) {
        programRepository.save(program);
    }
}
