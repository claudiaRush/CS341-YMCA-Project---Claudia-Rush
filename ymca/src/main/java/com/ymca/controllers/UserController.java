package com.ymca.controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.services.ProgramService;
import com.ymca.services.UserService;

@Controller
//@RequestMapping("/api/users/update")
@RequestMapping("/user")
//handle login and registration requests
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProgramService programService;

    // public UserController(UserService userService) {
    //     this.userService = userService;
    // }

@PostMapping("/login")
public String login(@RequestParam String username, @RequestParam String password) {
    Optional<User> user = userService.validateUser(username, password);
    return user.map(u -> "Login successful!").orElse("Invalid username or password");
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

    @GetMapping("/user-dashboard")
    public String showUserSchedule(Model model, Authentication authentication, @RequestParam(required = false) String success) {
        
        String username = authentication.getName();
        List<Program> upcomingPrograms = userService.getUpcomingProgramsForUser(username);

        List<Program> cancelledPrograms = userService.getCancelledProgramsForUser(username);

        System.out.println("Upcoming Programs: " + upcomingPrograms);

        // Add the list of upcoming programs to the model
        model.addAttribute("upcomingPrograms", upcomingPrograms);
        model.addAttribute("cancelledPrograms", cancelledPrograms);
        model.addAttribute("username", username);

        if (model.containsAttribute("availablePrograms")) {
            model.addAttribute("availablePrograms", model.asMap().get("availablePrograms"));
        }

        return "user-dashboard";
    }

    @GetMapping("/upcoming-programs")
    @ResponseBody
    public List<Program> getUpcomingPrograms() {
        return programService.findUpcomingPrograms(); // Make sure this method returns a list of programs
    }

    @GetMapping("/program-details/{id}")
    public String viewProgramDetails(@PathVariable int id, Model model) {
        Program program = programService.getProgram(id);
        if (program != null) {
            model.addAttribute("program", program);
            return "program-details";
        } else {
            return "redirect:/user/upcoming-programs";
        }
    }

    @GetMapping("/register-class")
    public String showClassRegistrationPage(@RequestParam("id") int classId, Model model) {
        Program program = programService.getProgram(classId);
        
        if (program == null) {
            System.out.println("No program found with classId: " + classId);
            // Handle the case where the class is not found (optional: redirect or show error page)
            return "error-page"; // You can create a custom error page template
        }

        // Add the class details to the model
        model.addAttribute("program", program);
        System.out.println("Rendering register-class page with program: " + program); // Log the program data
        // Return the Thymeleaf template name for the registration page
        return "register-class"; 
    }


    // Handle the actual registration of the user for the class
    @PostMapping("/register")
    public String registerUserForProgram(@RequestParam("id") int classId, Authentication authentication, Model model) {
        String username = authentication.getName();
        
        // Register the user for the class
        boolean isRegistered = userService.registerUserToProgram(username, classId);
        
        // Fetch the updated list of available programs
        List<Program> availablePrograms = userService.getUpcomingProgramsForUser(username);

        // Fetch the updated list of upcoming programs (for "My Schedule")
        List<Program> upcomingPrograms = userService.getUpcomingProgramsForUser(username);

        // Fetch any cancelled programs
        List<Program> cancelledPrograms = userService.getCancelledProgramsForUser(username);

        // Add updated data to the model
        model.addAttribute("availablePrograms", availablePrograms);
        model.addAttribute("upcomingPrograms", upcomingPrograms);
        model.addAttribute("cancelledPrograms", cancelledPrograms);

        // Redirect to dashboard page
        if (isRegistered) {
            model.addAttribute("registrationSuccess", true);  // Add success flag for display
        } else {
            model.addAttribute("registrationError", true);  // Add error flag for display
        }

        return "user-dashboard";  // Return to the same page without redirect
}

}
