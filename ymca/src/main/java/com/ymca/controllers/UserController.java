package com.ymca.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String userDashboard(Model model, Authentication authentication, 
        @RequestParam(required = false) String success, 
        @RequestParam(required = false) String error) {
        
        String username = authentication.getName();

        List<Program> availablePrograms = programService.findUpcomingPrograms();
        model.addAttribute("availablePrograms", availablePrograms);

        List<Program> registeredPrograms = userService.getUpcomingProgramsForUser(username);
        model.addAttribute("registeredPrograms", registeredPrograms);
        
        List<Program> cancelledPrograms = userService.getCancelledProgramsForUser(username);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // match your date format
        LocalDate today = LocalDate.now();

        List<Program> upcomingCancelledPrograms = cancelledPrograms.stream()
            .filter(program -> {
                try {
                    LocalDate date = LocalDate.parse(program.getClassDate(), formatter);
                    return !date.isBefore(today); // keep today and future dates
                } catch (Exception e) {
                    return false; // skip if parsing fails
                }
            })
            .collect(Collectors.toList());
            
        model.addAttribute("cancelledPrograms", upcomingCancelledPrograms);
        List<Integer> cancelledProgramIds = cancelledPrograms.stream()
            .map(Program::getClassId)
            .collect(Collectors.toList());
        model.addAttribute("cancelledProgramIds", cancelledProgramIds);

        System.out.println("Cancelled programs: " + cancelledPrograms.size());

        model.addAttribute("username", username);

        if (success != null) {
            model.addAttribute("registrationSuccess", true);
        }
        if (error != null) {
            model.addAttribute("registrationError", error); 
        }

        return "user-dashboard";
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
    public String registerUserForProgram(@RequestParam("id") int classId, Authentication authentication, RedirectAttributes redirect) {
        String username = authentication.getName();
        String failureReason = userService.registerUserToProgram(username, classId);

        if (failureReason != null) {
            redirect.addFlashAttribute("error", failureReason);
            return "redirect:/user/user-dashboard";
        }
        
        redirect.addFlashAttribute("success", true);
        return "redirect:/user/user-dashboard";
    }

}
