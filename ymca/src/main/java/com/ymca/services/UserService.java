package com.ymca.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Dependent;
import com.ymca.models.Enrollment;
import com.ymca.models.EnrollmentId;
import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.UserRepository;

//Handle login and User data retrieval
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProgramService programService;
    @Autowired
    private ProgramRepository programRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private DependentRepository dependentRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> validateUser(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);

        if (user.isPresent()) {
            // Compare hashed password
            if (passwordEncoder.matches(password, user.get().getPassword())) {
                return user;
            }
        }
        return Optional.empty();
    }

    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalStateException("Username already exists");
        }
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        return userRepository.save(user);
    }

    // Get user by ID
    public Optional<User> getUserById(int userId) {
        return userRepository.findById(userId);
    }

    public Map<Integer, String> getUserSchedule(int userId) {
        Map<Integer, String> schedule = new HashMap<>();

        List<Program> programs = userRepository.getUserSchedule(userId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Process the results and add to the schedule map
        for (Program program : programs) {
            // Extracting day of the month from the classDate
            LocalDate date = LocalDate.parse(program.getClassDate(), formatter);
            int day = date.getDayOfMonth();
            
            String classInfo = program.getClassName() + " - " + program.getTime();

            schedule.put(day, classInfo);
        }

        return schedule;
    }

    public void updateUser(User user) {
        userRepository.save(user);
    }

    public String registerParticipantToProgram(User owner, Integer participantId, Integer classId, 
            boolean isDependent) {
        Program program = programService.getProgram(classId);

        if (program == null) {
            return "Invalid user or program";
        }

        if (isDependent) {
            Optional<Dependent> optionalDependent = dependentRepository.findById(participantId);
            if (optionalDependent.isEmpty()) {
                return "Dependent not found.";
            }
    
            Dependent dependent = optionalDependent.get();
            if (!dependent.getUser().getUserId().equals(owner.getUserId())) {
                return "Unauthorized attempt to register this dependent.";
            }
        } else {
            if (!owner.getUserId().equals(participantId)) {
                return "Unauthorized attempt to register.";
            }
        }
    
        // Check for conflicts
        String conflict = checkForRegistrationConflict(participantId, classId, program.getClassDate(),
                program.getTime(), program.getCapacity(), program.getPrerequisites(), isDependent);
    
        if (conflict != null) return conflict;
    
        // Create Enrollment
        Enrollment enrollment = new Enrollment();
        EnrollmentId enrollmentId = new EnrollmentId(owner.getUserId(), classId, isDependent ? participantId : null);
        enrollment.setId(enrollmentId);
        enrollment.setProgram(program);
    
        System.out.println("Saving enrollment: userId=" + owner.getUserId() + ", dependentId=" + (isDependent ? participantId : "null") + ", classId=" + classId);
    
        enrollmentRepository.save(enrollment);
        return null;
    }

    public String checkConflictOnly(Integer participantId, Integer classId) {

        Optional<Dependent> optionalDependent = dependentRepository.findById(participantId);

        boolean isDependent = optionalDependent.isPresent();
        Program program = programService.getProgram(classId);

        if (program == null) {
            return "Invalid program";
        }

        return checkForRegistrationConflict(participantId, classId, program.getClassDate(), 
            program.getTime(), program.getCapacity(), program.getPrerequisites(), isDependent);
    }

    public List<Program> getUpcomingProgramsForUser(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        Integer userId = optionalUser.get().getUserId();
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        System.out.println("Fetching programs for " + username + " with date > " + currentDate);
        List<Program> programs = programRepository.findUpcomingProgramsForUser(userId, currentDate);
        for (Program p : programs) {
            System.out.println("Found class: " + p.getClassName() + " - Date: " + p.getClassDate());
        }
        return programRepository.findUpcomingProgramsForUser(userId, currentDate);

    }    

    public List<Program> getCancelledProgramsForUser(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        Integer userId = optionalUser.get().getUserId();
        return programRepository.findCancelledProgramsByUser(userId);
    }

    public boolean unregisterUserFromProgram(String username, Integer classId, Integer dependentId) {
        if (dependentId != null) {
            Optional<Dependent> optionalDependent = dependentRepository.findById(dependentId);
            if (optionalDependent.isPresent()) {
                Dependent dependent = optionalDependent.get();
                
                EnrollmentId enrollmentId = new EnrollmentId(dependent.getUser().getUserId(), classId, dependent.getDependentId());
                Optional<Enrollment> enrollment = enrollmentRepository.findById(enrollmentId);
                if (enrollment.isPresent()) {
                    enrollmentRepository.delete(enrollment.get());
                    return true;
                }
            }
        } else {
            // Handle regular user unregistration logic
            Optional<User> optionalUser = userRepository.findByUsername(username);
            Program program = programRepository.findByClassId(classId);
            
            if (optionalUser.isPresent() && program != null) {
                User user = optionalUser.get();
                Optional<Enrollment> enrollment = enrollmentRepository.findById_UserIdAndProgram_ClassId(user.getUserId(), classId);
                if (enrollment.isPresent()) {
                    enrollmentRepository.delete(enrollment.get());
                    return true;
                }
            }
        }
        
        return false;
    }

    //Helper method to check for conflicts
    private String checkForRegistrationConflict(Integer participantId, Integer classId, String classDate,
        String startTime, int capacity, String prerequisiteName, boolean isDependent) {
        
        EnrollmentId enrollmentId;

        if (isDependent) {
            Optional<Dependent> optionalDependent = dependentRepository.findById(participantId);
            if (optionalDependent.isEmpty()) {
                return "Dependent not found.";
            }
            Dependent dependent = optionalDependent.get();
            Integer ownerId = dependent.getUser().getUserId();

            enrollmentId = new EnrollmentId(ownerId, classId, participantId);
        } else {
            enrollmentId = new EnrollmentId(participantId, classId, null);
        }

        if (enrollmentRepository.existsById(enrollmentId)) {
            return "You are already enrolled for this class.";
        }

        boolean timeConflict;
        if (isDependent) {
            timeConflict = !dependentRepository
                .findConflictingClassesForDependent(participantId, classDate, startTime)
                .isEmpty();
        } else {
            timeConflict = !userRepository
                .findConflictingClassesForUser(participantId, classDate, startTime)
                .isEmpty();
        }

        if (timeConflict) {
            return "You are already registered for another class at this time.";
        }

        int enrolledCount = enrollmentRepository.countByProgram_ClassId(classId);
        if (enrolledCount >= capacity) {
            return "Sorry, this class is full.";
        }

        if (prerequisiteName != null && !prerequisiteName.isBlank()) {
            boolean passed = enrollmentRepository.hasPassedPrerequisite(participantId, classId);
            if (!passed) {
                return "You must pass the prerequisite in order to register for this class.";
            }
        }

        return null; // no conflicts
    }
}
