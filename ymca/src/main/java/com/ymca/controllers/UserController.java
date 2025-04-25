package com.ymca.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ymca.models.Dependent;
import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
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

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private DependentRepository dependentRepository;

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
    
        // Fetching the list of available programs
        List<Program> availablePrograms = programService.findUpcomingPrograms();
        model.addAttribute("availablePrograms", availablePrograms);
    
        // Create a map for enrolled count of each program
        Map<Integer, Integer> programEnrollmentMap = new LinkedHashMap<>();
        for (Program program : availablePrograms) {
            int enrolledCount = enrollmentRepository.countByProgram_ClassId(program.getClassId());
            programEnrollmentMap.put(program.getClassId(), enrolledCount);
        }
    
        // Send the program enrollment map separately to Thymeleaf
        model.addAttribute("programEnrollmentMap", programEnrollmentMap);
    
        // Fetch registered and cancelled programs
        List<Program> registeredPrograms = userService.getUpcomingProgramsForUser(username);
        model.addAttribute("registeredPrograms", registeredPrograms);
        System.out.println("Registered programs: " + registeredPrograms.size());

    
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
            model.addAttribute("success", success);
        }        
        if (error != null) {
            model.addAttribute("registrationError", error); 
        }
    
        return "user/user-dashboard";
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
    public String showClassRegistrationPage(@RequestParam("id") int classId, 
            Authentication authentication, Model model) {
        Program program = programService.getProgram(classId);
        
        if (program == null) {
            return "error-page"; // You can create a custom error page template
        }

        String username = authentication.getName();
        Optional<User> optionalUser = userService.findByUsername(username);

        if (optionalUser.isEmpty()) {
            return "error-page";
        }

        User user = optionalUser.get();
        List<Dependent> dependents = dependentRepository.findByUser(user)
            .stream()
            .filter(Dependent::isActive)
            .toList();

        model.addAttribute("program", program);
        model.addAttribute("user", user);
        model.addAttribute("userId", user.getUserId());
        model.addAttribute("dependents", dependents);
        
        return "user/register-class"; 
    }


    // Handle the actual registration of the user for the class
    @PostMapping("/register")
    public String registerUserForProgram(@RequestParam("classId") Integer classId, 
            @RequestParam("userId") Integer participantId, Authentication authentication, 
            RedirectAttributes redirect) {
        String username = authentication.getName();

        Optional<User> optionalUser = userService.findByUsername(username);
        if (optionalUser.isEmpty()) {
            redirect.addFlashAttribute("error", "User not found.");
            return "redirect:/user/user-dashboard";
        }

        //check if registering a dependent or self
        User user = optionalUser.get();
        boolean isUser = (user.getUserId() == participantId);

        // Check if there is a reason the user cannot register for the class
        String failureReason;
        if (isUser) {
            failureReason = userService.registerUserToProgram(username, classId);
        } else {
            failureReason = userService.registerDependentToProgram(user, participantId, classId);
        }
        //String failureReason = userService.registerUserToProgram(username, classId);

        if (failureReason != null) {
            redirect.addFlashAttribute("error", failureReason);
            redirect.addAttribute("classId", classId); // So the program can be reloaded
            return "redirect:/user/class-registration";
        }
        
        Program program = programService.getProgram(classId);
        String successMessage = "Registration successful for " + program.getClassName() + 
                            " on " + program.getClassDate() + 
                            " at " + program.getTime() + ".";

        redirect.addFlashAttribute("success", successMessage);
        return "redirect:/user/user-dashboard";
    }

    @GetMapping("/check-conflict")
    @ResponseBody
    public Map<String, Object> checkConflict(@RequestParam("id") int classId, Authentication auth) {
        String username = auth.getName();
        String result = userService.checkConflictOnly(username, classId);

        Map<String, Object> response = new HashMap<>();
        if (result != null) {
            response.put("conflict", true);
            response.put("message", result);
        } else {
            response.put("conflict", false);
        }
        return response;
    }

    @GetMapping("/user-class-details/{id}")
    public String showClassDetails(@PathVariable("id") Integer id, Model model) {
        Program program = programService.getProgram(id);
        model.addAttribute("program", program);
        return "user/user-class-details";
    }

    @GetMapping("/unregister")
    public String unregisterUserFromProgram(@RequestParam("id") Integer classId, Authentication authentication, RedirectAttributes redirect) {
        String username = authentication.getName();
        boolean removed = userService.unregisterUserFromProgram(username, classId);

        if (removed) {
            redirect.addAttribute("success", "You have been unregistered from the class.");

        } else {
            redirect.addAttribute("error", "Could not remove registration.");
        }

        return "redirect:/user/user-dashboard";
    }

    @GetMapping("/account-details")
    public String viewUserAccount(Authentication authentication, Model model) {
        String username = authentication.getName(); // Gets the logged-in username
        Optional<User> optionalUser = userService.findByUsername(username); // You need this method in your service

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            model.addAttribute("user", user);

            List<Dependent> dependents = dependentRepository.findByUser(user)
            .stream()
            .filter(Dependent::isActive) // only active ones
            .collect(Collectors.toList());
            model.addAttribute("dependents", dependents);
        
        }
        return "user/account-details";
    }

    @PostMapping("/add-dependent")
    public String addDependent(@ModelAttribute Dependent dependent,Authentication authentication,
        RedirectAttributes redirectAttributes) {

        String username = authentication.getName();
        Optional<User> optionalUser = userService.findByUsername(username);

        if (optionalUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/user/account-details";
        }

        User user = optionalUser.get();

        // 10 dependents limit
        List<Dependent> dependents = dependentRepository.findByUser(user);
        if (dependents.size() >= 10) {
            redirectAttributes.addFlashAttribute("error", "You can only add up to 10 dependents.");
            return "redirect:/user/account-details";
        }

        dependent.setUser(user);
        dependent.setActive(true);
        dependentRepository.save(dependent);
        redirectAttributes.addFlashAttribute("success", "Dependent added successfully!");

        return "redirect:/user/account-details";
    }

    @PostMapping("/remove-dependent") //soft delete
    public String deleteDependent(@RequestParam("dependentId") Integer dependentId,
        RedirectAttributes redirectAttributes) {
        
         Optional<Dependent> optionalDependent = dependentRepository.findById(dependentId);

        if (optionalDependent.isPresent()) {
            Dependent dependent = optionalDependent.get();
            dependent.setActive(false);
            dependentRepository.save(dependent);
           redirectAttributes.addFlashAttribute("success", "Dependent removed.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Dependent not found.");
        }
        
        return "redirect:/user/account-details";
    }


}
