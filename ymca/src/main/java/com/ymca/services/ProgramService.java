package com.ymca.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
        if(checkTimeConflict(program.getLocation(), program.getClassDate(), program.getTime())){
            return false;
        }
        programRepository.save(program);
        return true;
    }

    public boolean checkTimeConflict(String location, String date, String time){
        String normalizedTime = normalizeTime(time);  // Make sure it's in HH:mm:ss
        System.out.println("Checking for conflict with: location=" + location + ", date=" + date + ", time=" + normalizedTime);

        List<Program> conflictingProgram = programRepository.findConflictingPrograms(location, date, normalizedTime);
        System.out.println("Conflicting programs found: " + conflictingProgram);
        return !conflictingProgram.isEmpty();
    }

    private String normalizeTime(String time) {
        // Make sure it's in HH:mm:ss format
        try {
            LocalTime parsed = LocalTime.parse(time);
            return parsed.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        } catch (DateTimeParseException e) {
            // If something goes wrong, just return the time as-is (fallback)
            return time;
        }
    }

    public List<Program> findUpcomingPrograms() {
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        return programRepository.findUpcomingPrograms(currentDate);
    }

    public void deleteProgram(Integer classId) {
        programRepository.deleteClass(classId);
    }    

}
