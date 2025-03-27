package com.ymca.services;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.repositories.UserRepository;

//Handle login and User data retrieval
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> validateUser(String username, String password) {
        return userRepository.findByUsername(username)
            .map(user -> {
                System.out.println("🔍 Stored Hash: " + user.getPassword());
                System.out.println("🔍 Entered Password: " + password);
                boolean matches = passwordEncoder.matches(password, user.getPassword());
                System.out.println("✅ Password Match? " + matches);
                return matches ? user : null;
            });
        }

    public User registerUser(String username, String password, String email, String firstName, String lastName, LocalDate birthdate) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // Hash password
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setBirthdate(birthdate);
        
        return userRepository.save(user);
    }

    // Get user by ID
    public Optional<User> getUserById(int userId) {
        return userRepository.findById(userId);
    }

    public Map<Integer, String> getUserSchedule(int userId) {
        Map<Integer, String> schedule = new HashMap<>();

        List<Program> programs = userRepository.getUserSchedule(userId);

        // Process the results and add to the schedule map
        for (Program program : programs) {
            // Assuming the 'classDate' is a String or Date
            // Extracting day of the month from the classDate
            int day = program.getClassDate().getDayOfMonth();
            String classInfo = program.getClassName() + " - " + program.getTime();

            schedule.put(day, classInfo);
        }

        return schedule;
    }

    public void updateUser(User user) {
        userRepository.save(user);
    }
}
