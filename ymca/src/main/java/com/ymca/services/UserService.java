package com.ymca.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Enrollment;
import com.ymca.models.EnrollmentId;
import com.ymca.models.Program;
import com.ymca.models.User;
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

    public String registerUserToProgram(String username, Integer classId) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        Program program = programService.getProgram(classId);

        if (optionalUser.isEmpty() || program == null) {
            return "Invalid user or program";
        }

        User user = optionalUser.get();

        EnrollmentId enrollmentId = new EnrollmentId();
        enrollmentId.setUserId(user.getUserId());
        enrollmentId.setClassId(classId);

        boolean alreadyEnrolled = enrollmentRepository.existsById(enrollmentId);
        if (alreadyEnrolled) {
            return "You are already enrolled for this class.";
        }

        String classDate = program.getClassDate();
        String startTime = program.getTime();

        boolean timeConflict = !userRepository.findConflictingClassesForUser(user.getUserId(), classDate, startTime).isEmpty();
        if (timeConflict) {
            return "You are already registered for another class at this time.";
        }
        
        int enrolledCount = enrollmentRepository.countByProgram_ClassId(classId); 
        if (enrolledCount >= program.getCapacity()) {
            return "Sorry, this class is full.";
        }

        Integer userId = user.getUserId();
        String prerequisiteName = program.getPrerequisites();
        if (prerequisiteName != null && !prerequisiteName.isBlank()) {
            boolean passedPrerequisite = enrollmentRepository.hasPassedPrerequisite(userId, classId);
            if (!passedPrerequisite) {
                return "You must pass the prerequisite in order to register for this class.";
            }
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setId(enrollmentId);
        enrollment.setUser(user);
        enrollment.setProgram(program);

        enrollmentRepository.save(enrollment);
    
        return null;
    }

    public String checkConflictOnly(String username, Integer classId) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        Program program = programService.getProgram(classId);
    
        if (optionalUser.isEmpty() || program == null) {
            return "Invalid user or program";
        }
    
        User user = optionalUser.get();
    
        EnrollmentId enrollmentId = new EnrollmentId();
        enrollmentId.setUserId(user.getUserId());
        enrollmentId.setClassId(classId);
    
        boolean alreadyEnrolled = enrollmentRepository.existsById(enrollmentId);
        if (alreadyEnrolled) {
            return "You are already enrolled for this class";
        }
    
        String classDate = program.getClassDate();
        String startTime = program.getTime();
    
        boolean timeConflict = !userRepository.findConflictingClassesForUser(user.getUserId(), classDate, startTime).isEmpty();
        if (timeConflict) {
            return "You are already registered for another class at this time";
        }
    
        int enrolledCount = enrollmentRepository.countByProgram_ClassId(classId); 
        if (enrolledCount >= program.getCapacity()) {
            return "Sorry, this class is full";
        }

        String prerequisiteName = program.getPrerequisites();
        if (prerequisiteName != null && !prerequisiteName.isBlank()) {
            boolean passedPrerequisite = enrollmentRepository.hasPassedPrerequisite(user.getUserId(), classId);
            if (!passedPrerequisite) {
                return "You must pass the prerequisite in order to register for this class.";
            }
        }
    
        return null;
    }

    public List<Program> getUpcomingProgramsForUser(String username) {
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        System.out.println("Fetching programs for " + username + " with date > " + currentDate);
        List<Program> programs = programRepository.findUpcomingProgramsForUser(username, currentDate);
        for (Program p : programs) {
            System.out.println("Found class: " + p.getClassName() + " - Date: " + p.getClassDate());
        }
        return programRepository.findUpcomingProgramsForUser(username, currentDate);

    }    

    public List<Program> getCancelledProgramsForUser(String username) {
        // Assuming you have an 'Enrollment' table that links Users to Programs
        return programRepository.findCancelledProgramsByUser(username);
    }

    public boolean unregisterUserFromProgram(String username, Integer classId) {
        Optional<User> user = userRepository.findByUsername(username);
        Program program = programRepository.findByClassId(classId);
        
        if (user != null && program != null) {
            Enrollment enrollment = enrollmentRepository.findByUserAndProgram(user, program);
            if (enrollment != null) {
                enrollmentRepository.delete(enrollment);
                return true;
            }
        }
        return false;
    }
    
    
    
}
