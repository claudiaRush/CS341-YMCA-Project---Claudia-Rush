package com.ymca.controllers;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("message", "Welcome to the YMCA Dashboard!");
        return "home"; // Maps to src/main/resources/templates/home.html
    }

    @PostMapping("/submit")
    public String handleButtonClick(Model model) {
        // Handle the logic you want to trigger on button click
        model.addAttribute("message", "Button clicked!");
        return "index";  // Return to the same page, or another page if needed
    }
}
