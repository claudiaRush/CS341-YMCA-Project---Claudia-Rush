package com.ymca.controllers;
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
        return "user-dashboard"; // Redirects to the user dashboard template
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard() {
        return "admin-dashboard"; // Redirects to the admin dashboard template
    }

    @GetMapping("/instructor-dashboard")
    public String instructorDashboard() {
        return "instructor-dashboard"; // Redirects to the instructor dashboard template
    }

    @GetMapping("/front-desk-dashboard")
    public String frontDeskDashboard() {
        return "front-desk-dashboard"; // Redirects to the front desk dashboard template
    }
}
