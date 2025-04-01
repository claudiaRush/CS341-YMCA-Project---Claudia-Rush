package com.ymca.controllers;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ymca.models.User;
import com.ymca.services.UserService;

@RestController
@RequestMapping("/api/users/update")
//handle login and registration requests
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

// TODO: check username and password independently
// Login endpoint
// @PostMapping("/login")
// public String login(@RequestParam String username, @RequestParam String password) {
//     Optional<User> userOptional = userService.findByUsername(username);

//     if (userOptional.isEmpty()) {
//         return "Invalid username"; // First check: username does not exist
//     }

//     User user = userOptional.get();
    
//     if (!user.getPassword().equals(password)) {
//         return "Invalid password"; // Second check: password is incorrect
//     }

//     return "Login successful!"; // If both checks pass, return success
// }
// old
@PostMapping("/login")
public String login(@RequestParam String username, @RequestParam String password) {
    Optional<User> user = userService.validateUser(username, password);
    return user.map(u -> "Login successful!").orElse("Invalid username or password");
}

    // Register endpoint
    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String email, @RequestParam String password,
        @RequestParam String firstName, @RequestParam String lastName, @RequestParam LocalDate birthdate) {
        // Save user to database
        userService.registerUser(username, password, email, firstName, lastName, birthdate);

        return "redirect:/home";  // Redirect to home/login page after successful registration
    }

    // Get user by ID endpoint
    @GetMapping("/{id}")
    public Optional<User> getUserById(@PathVariable int id) {
        return userService.getUserById(id);
    }

    @GetMapping("/schedule/{userId}")
    public Map<Integer, String> getUserSchedule(@PathVariable int userId) {
        return userService.getUserSchedule(userId);
    }

    @PutMapping("/update")
    public void updateUser(@RequestBody User user) {
        userService.updateUser(user);
    }
}
