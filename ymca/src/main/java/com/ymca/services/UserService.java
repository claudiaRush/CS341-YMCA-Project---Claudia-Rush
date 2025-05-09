/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.dto.RegistrationRequest;
import com.ymca.models.Dependent;
import com.ymca.models.Program;
import com.ymca.models.RegistrationInfo;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.UserRepository;

import jakarta.transaction.Transactional;

/* Handle user business logic, including login and registration, account status, and managing dependents */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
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

        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
            return user;
        }
        return Optional.empty();
    }

    public void registerUser(RegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Username already exists");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAccountStatus("active");
        user.setMember(false);
        user.setBirthdate(request.getBirthdate());
        userRepository.save(user);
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

    // Only get upcoming programs for the next week
    public List<Map<String, Object>> getUpcomingProgramsForUserAndDependents(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        User user = optionalUser.get();
        LocalDate currentDate = LocalDate.now();
        String currentDateStr = currentDate.toString();
        LocalDate oneWeekFromNow = currentDate.plusDays(7);

        List<Map<String, Object>> schedule = new ArrayList<>();

        List<Program> userPrograms = programRepository.findUpcomingProgramsForUser(user.getUserId(), currentDateStr);
        for (Program program : userPrograms) {
            if (program.getClassDate() != null) {
                LocalDate classDate = LocalDate.parse(program.getClassDate()); // parse from String
                if (!classDate.isBefore(currentDate) && !classDate.isAfter(oneWeekFromNow)) {
                    Map<String, Object> map = new HashMap<>();
                map.put("program", program);
                map.put("participantName", user.getFirstName() + " " + user.getLastName());
                map.put("participantId", user.getUserId());
                map.put("participantType", "user");
                schedule.add(map);
                }
            }
        }

        List<Dependent> dependents = dependentRepository.findByUser(user);
        for (Dependent dep : dependents) {
            List<Program> depPrograms = programRepository.findUpcomingProgramsForDependent(dep.getDependentId(), currentDateStr);
            for (Program program : depPrograms) {
                if (program.getClassDate() != null) {
                    LocalDate classDate = LocalDate.parse(program.getClassDate()); // parse from String
                    if (!classDate.isBefore(currentDate) && !classDate.isAfter(oneWeekFromNow)) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("program", program);
                        map.put("participantName", dep.getFirstName() + " " + dep.getLastName());
                        map.put("participantId", dep.getDependentId());
                        map.put("participantType", "dependent");
                        schedule.add(map);
                    }
                }
            }
        }
        
        return schedule;
    }

    // Get all the upcoming registered programs from the current date
    public List<RegistrationInfo> getAllRegisteredPrograms(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        User user = optionalUser.get();
        List<RegistrationInfo> registrations = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String todayStr = today.toString();

        List<Program> userPrograms = programRepository.findUpcomingProgramsForUser(user.getUserId(), todayStr);
        for (Program program : userPrograms) {
            RegistrationInfo info = new RegistrationInfo();
            info.setProgram(program);
            info.setSession(program.getProgramSession());
            info.setParticipantName(user.getFirstName() + " " + user.getLastName());
            info.setParticipantId(user.getUserId());
            info.setParticipantType("user");
            registrations.add(info);
        }
    
        // For dependents
        List<Dependent> dependents = dependentRepository.findByUser(user);
        for (Dependent dep : dependents) {
            List<Program> depPrograms = programRepository.findUpcomingProgramsForDependent(dep.getDependentId(), todayStr);
            for (Program program : depPrograms) {
                RegistrationInfo info = new RegistrationInfo();
                info.setProgram(program);
                info.setSession(program.getProgramSession());
                info.setParticipantName(dep.getFirstName() + " " + dep.getLastName());
                info.setParticipantId(dep.getDependentId());
                info.setParticipantType("dependent");
                registrations.add(info);
            }
        }
        
        return registrations;
    }


    public List<Program> getCancelledPrograms(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return Collections.emptyList();
        }

        Integer userId = optionalUser.get().getUserId();
        List<Program> cancelledProgramsByUser = programRepository.findCancelledProgramsByUser(userId);
        List<Program> cancelledProgramsByDependent = programRepository.findCancelledProgramsByDependent(userId);

        Set<Program> combinedCancelledPrograms = new HashSet<>();
        combinedCancelledPrograms.addAll(cancelledProgramsByUser);
        combinedCancelledPrograms.addAll(cancelledProgramsByDependent);

        return new ArrayList<>(combinedCancelledPrograms);
    }

   
    // Methods for user manger page
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> searchByName(String firstName, String lastName) {
        if ((firstName == null || firstName.isBlank()) && (lastName == null || lastName.isBlank())) {
            return getAllUsers();
        }
        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            firstName != null ? firstName : "", 
            lastName != null ? lastName : ""
        );
    }
    
    @Transactional
    public void toggleActiveStatus(Integer userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            String currentStatus = user.getAccountStatus();
    
            if ("active".equalsIgnoreCase(currentStatus)) {
                //first remove users/any dependents from registered classes
                enrollmentRepository.deleteByUser_UserId(userId);
                List<Dependent> dependents = dependentRepository.findByUser_UserId(userId);
                for (Dependent dependent : dependents) {
                    enrollmentRepository.deleteByDependent_DependentId(dependent.getDependentId());
                }

                user.setAccountStatus("inactive");
            } else {
                user.setAccountStatus("active");
            }
    
           userRepository.save(user);
        }
    }
}
