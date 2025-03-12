package com.ymca.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.repositories.UserRepository;

//Handle login and User data retrieval
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> validateUser(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password));
    }

    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalStateException("Username already exists");
        }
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
