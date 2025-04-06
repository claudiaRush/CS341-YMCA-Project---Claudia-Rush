package com.ymca.services;

import java.time.LocalDate;
import java.time.LocalTime;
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

    public boolean createProgram(Program program) {
        System.out.println("Saving program with date: " + program.getClassDate());
        if(checkTimeConflict(program.getLocation(), program.getClassDate(), program.getTime())){
            return false;
        }
        programRepository.save(program);
        return true;
    }

    public boolean checkTimeConflict(String location, LocalDate date, LocalTime time){
        List<Program> conflictingProgram = programRepository.findConflictingPrograms(location, date, time);
        return !conflictingProgram.isEmpty();
    }
}
