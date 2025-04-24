package com.ymca.controllers;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String home() {
        return "home"; // Maps to src/main/resources/templates/home.html
    }

    @GetMapping("/user-dashboard")
    public String userDashboard() {
        return "user/user-dashboard"; // Redirects to the user dashboard template
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(Authentication authentication) {
       return "admin/admin-dashboard";
    }

    // @GetMapping("/instructor-dashboard")
    // public String instructorDashboard(Authentication authentication) {
    //     return "instructor-dashboard"; // Redirects to the instructor dashboard template
    // }

    @GetMapping("/front-desk-dashboard")
    public String frontDeskDashboard() {
        return "front-desk/front-desk-dashboard"; // Redirects to the front desk dashboard template
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // should point to login.html
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register"; // should point to register.html
    }

    @GetMapping("/programs")
    public String showProgramsPage() {
        return "programs"; // should point to programs.html
    }
}
