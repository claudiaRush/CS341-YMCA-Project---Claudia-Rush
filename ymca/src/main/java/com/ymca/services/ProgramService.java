/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.models.Enrollment;
import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.TeachesRepository;

/* The Program Service calls the queries in the repository layer and handles logic */
@Service
public class ProgramService {

    @Autowired
    private ProgramRepository programRepository;
    
    @Autowired
    private TeachesRepository teachesRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // Get a program by ID
    public Program getProgram(int classId) {
        return programRepository.findById(classId).orElse(null);
    }

    // Get all programs
    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    // Save new program to program and teaches table
    public boolean createProgram(Program program, Integer instructorId) {
        if(checkTimeConflict(program.getLocation(), program.getClassDate(), program.getTime())){
            return false;
        }
        programRepository.save(program);
        teachesRepository.insertTeaching(program.getClassId(), instructorId);
        return true;
    }

    // Check for date/time/location conflicts before admins adds a class
    public boolean checkTimeConflict(String location, String date, String time){
        String normalizedTime = normalizeTime(time);
       
        List<Program> conflictingProgram = programRepository.findConflictingPrograms(location, date, normalizedTime);
        return !conflictingProgram.isEmpty();
    }

    // Helper method
    private String normalizeTime(String time) {
        try {
            LocalTime parsed = LocalTime.parse(time);
            return parsed.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        } catch (DateTimeParseException e) {
            return time;
        }
    }

    public List<Program> findUpcomingPrograms() {
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        return programRepository.findUpcomingPrograms(currentDate);
    }

    public Program getProgramWithInstructor(Integer classId) {
        Program program = programRepository.findById(classId).orElse(null);
        if (program != null) {
            List<Teaches> teachesList = teachesRepository.findById_ClassId(classId);
            if (!teachesList.isEmpty()) {
                Staff instructor = teachesList.get(0).getStaff();
            }
        }
        return program;
    }

    // Returns all programs/their class dates for the instructor's roster
    public List<String> getRosterForClass(int classId) {
        List<Enrollment> enrollments = enrollmentRepository.findByProgram_ClassId(classId);

        List<String> roster = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            if (enrollment.getUser() != null) {
                String name = enrollment.getUser().getFirstName() + " " + enrollment.getUser().getLastName();
                roster.add(name);
            } 
            // Check if the dependent is not null and add to the roster
            else if (enrollment.getDependent() != null) {
                String name = enrollment.getDependent().getFirstName() + " " + enrollment.getDependent().getLastName();
                roster.add(name);
            }
        }

        return roster;
    }

    public void cancelProgram(Integer classId) {
        programRepository.cancelClass(classId);
    }
    
    // Help keep track of the capacity for each Program
    public Map<Integer, Integer> getEnrollmentCounts(List<Program> availablePrograms){

        Map<Integer, Integer> programEnrollmentMap = new LinkedHashMap<>();
        for (Program program : availablePrograms) {
            int enrolledCount = enrollmentRepository.countByProgram_ClassId(program.getClassId());
            programEnrollmentMap.put(program.getClassId(), enrolledCount);
        }

        return programEnrollmentMap;
    }
    
}
