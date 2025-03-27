package com.ymca.controllers;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.ymca.dto.LoginRequest;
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
    public String handleLogin(@ModelAttribute LoginRequest loginRequest, Model model) {
        System.out.println("🔍 Inside handleLogin method!");
        Optional<User> user = userService.validateUser(loginRequest.getUsername(), loginRequest.getPassword());
        if (user.isPresent()) {
            return "redirect:/user-dashboard";
        }

        // Try logging in as Staff
        Optional<Staff> staff = staffService.validateStaff(loginRequest.getUsername(), loginRequest.getPassword());
        if (staff.isPresent()) {
            String role = staff.get().isAdmin() ? "ADMIN" :
                      staff.get().isInstructor() ? "INSTRUCTOR" :
                      staff.get().isFrontDesk() ? "FRONT_DESK" : "UNKNOWN";
            model.addAttribute("staffUsername", staff.get().getStaffUsername());
            model.addAttribute("role", role);
            
            switch (role) {
                case "ADMIN" -> {
                    return "redirect:/admin-dashboard";  // Redirect to admin dashboard
                }
                case "INSTRUCTOR" -> {
                    return "redirect:/instructor-dashboard";  // Redirect to instructor dashboard
                }
                case "FRONT_DESK" -> {
                    return "redirect:/front-desk-dashboard";  // Redirect to front desk dashboard
                }
                default -> {
                }
            }
        }

        // If no match, return unauthorized
        //model.addAttribute("error", "Invalid credentials");
        return "redirect:/login?error";
    }
}
