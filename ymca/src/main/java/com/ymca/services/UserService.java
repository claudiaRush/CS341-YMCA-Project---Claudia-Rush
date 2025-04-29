package com.ymca.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Dependent;
import com.ymca.models.Enrollment;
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

    @Autowired
    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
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

    public List<Dependent> findDependentsByUserId(Integer userId) {
        return dependentRepository.findByUser_UserId(userId);
    }

    public Optional<Dependent> findDependentByDependentId(Integer dependentId) {
        return dependentRepository.findById(dependentId);  // Assuming you have a dependentRepository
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
        return programs;
    }

    public List<Program> getCancelledProgramsForUser(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        Integer userId = optionalUser.get().getUserId();
        return programRepository.findCancelledProgramsByUser(userId);
    }
}
