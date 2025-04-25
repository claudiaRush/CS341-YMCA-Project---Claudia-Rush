package com.ymca.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.models.Enrollment;
import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.TeachesRepository;
import com.ymca.repositories.UserRepository;

@Service
public class ProgramService {

    @Autowired
    private ProgramRepository programRepository;
    
    @Autowired
    private TeachesRepository teachesRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DependentRepository dependentRepository;

    // Get a program by ID
    public Program getProgram(int classId) {
        return programRepository.findById(classId).orElse(null);
    }

    // Get all programs
    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    public boolean createProgram(Program program, Integer instructorId) {
        if(checkTimeConflict(program.getLocation(), program.getClassDate(), program.getTime())){
            return false;
        }
        programRepository.save(program);
        teachesRepository.insertTeaching(program.getClassId(), instructorId); //also save to teaches table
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

    // public void deleteProgram(Integer classId) {
    //     programRepository.deleteClass(classId);
    // }    

    public Program getProgramWithInstructor(Integer classId) {
        Program program = programRepository.findById(classId).orElse(null);
        if (program != null) {
            List<Teaches> teachesList = teachesRepository.findById_ClassId(classId);
            if (!teachesList.isEmpty()) {
                Staff instructor = teachesList.get(0).getStaff();
                System.out.println("Instructor: " + instructor.getFirstName() + " " + instructor.getLastName());
            } else {
                System.out.println("No instructor found for classId: " + classId);
            }
            } else {
                System.out.println("Program not found for classId: " + classId);
            }
        return program;
    }

    public List<String> getRosterForClass(int classId) {
        List<Enrollment> enrollments = enrollmentRepository.findById_ClassId(classId);

        List<String> roster = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            Integer id = enrollment.getId().getUserId();

            userRepository.findById(id).ifPresentOrElse(
                user -> roster.add(user.getFirstName() + " " + user.getLastName()),
                () -> dependentRepository.findById(id).ifPresent(
                    dependent -> roster.add(dependent.getFirstName() + " " + dependent.getLastName())
                )
            );
        }

        return roster;
    }

    public void cancelProgram(Integer classId) {
        programRepository.cancelClass(classId);
    }
    

}
