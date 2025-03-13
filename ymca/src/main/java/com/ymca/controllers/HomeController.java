package com.ymca.controllers;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.ymca.dto.LoginRequest;
import com.ymca.dto.LoginResponse;
import com.ymca.models.Staff;
import com.ymca.models.User;
import com.ymca.services.StaffService;
import com.ymca.services.UserService;

@Controller
public class HomeController {
    @Autowired
    private UserService userService;

    @Autowired
    private StaffService staffService;

    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("message", "Welcome to the YMCA Dashboard!");
        return "home"; // Maps to src/main/resources/templates/home.html
    }

    @PostMapping("/login")
    public ResponseEntity<?> handleLogin(@ModelAttribute LoginRequest loginRequest) {
        Optional<User> user = userService.validateUser(loginRequest.getUsername(), loginRequest.getPassword());
        if (user.isPresent()) {
            return ResponseEntity.ok("User logged in successfully");
        }

        // Try logging in as Staff
        Optional<Staff> staff = staffService.validateStaff(loginRequest.getUsername(), loginRequest.getPassword());
        if (staff.isPresent()) {
            String role = staff.get().isAdmin() ? "ADMIN" :
                      staff.get().isInstructor() ? "INSTRUCTOR" :
                      staff.get().isFrontDesk() ? "FRONT_DESK" : "UNKNOWN";
            return ResponseEntity.ok(new LoginResponse(staff.get().getStaffUsername(), role));
        }

        // If no match, return unauthorized
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }
}
