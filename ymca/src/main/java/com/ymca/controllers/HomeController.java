/* CONTRIBUTERS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

import com.ymca.dto.RegistrationRequest;
import com.ymca.models.Program;
import com.ymca.models.ProgramSession;
import com.ymca.models.Staff;
import com.ymca.repositories.ProgramRepository;
import com.ymca.services.ProgramService;
import com.ymca.services.ProgramSessionService;
import com.ymca.services.StaffService;
import com.ymca.services.UserService;
import java.nio.file.Path;

/* The Home controller links the front and backend to show home pages before logging in, as 
well as the "home pages" when different user types log in */
@Controller
public class HomeController {

    @Autowired
    private ProgramService programService;
    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private ProgramSessionService programSessionService;

    @Autowired
    private UserService userService;

    @Autowired
    private StaffService staffService;

    // Load the home.html page
    @GetMapping("/home")
    public String home() {
        return "home";
    }

    // Load the user dashboard page
    @GetMapping("/user-dashboard")
    public String userDashboard() {
        return "user/user-dashboard"; // Redirects to the user dashboard template
    }

    // Load the admin dashboard page, populate it with any current programs and a program search bar
    @GetMapping("/admin-dashboard")
    public String adminDashboard(@RequestParam(value = "query", required = false) String query, Model model) {
        List<Program> availablePrograms = programService.findUpcomingPrograms();
        List<ProgramSession> availableSessions = programSessionService.getAllSessionsWithUpcomingProgramsOnly();
        model.addAttribute("availablePrograms", availablePrograms);
        model.addAttribute("availableSessions", availableSessions);
        
        List<Program> allPrograms = availableSessions.stream()
            .flatMap(session -> session.getPrograms().stream())
            .collect(Collectors.toList());
        model.addAttribute("programEnrollmentMap", programService.getEnrollmentCounts(allPrograms));

        if (query != null && !query.isEmpty()) {
            List<Program> searchResults = programRepository.findByClassNameContainingIgnoreCase(query);
            model.addAttribute("searchResults", searchResults);
            model.addAttribute("query", query);
        }

        return "admin/admin-dashboard";
    }

    // Load the instructor dashboard and populate it with any classes the instructor teaches
    @GetMapping("/instructor-dashboard")
    public String getInstructorDashboard(Authentication authentication, Model model) {
        System.out.println("Getting dashboard...");
        String username = authentication.getName();
        Optional<Staff> staff = staffService.findByUsername(username);

        if (staff.isPresent() && staff.get().isInstructor()) {
            System.out.println("Staff is instructor");
            Staff instructor = staff.get();

            List<Program> programs = staffService.getProgramsForInstructor(instructor.getStaffId());
            System.out.println("Programs found: " + programs.size());
            model.addAttribute("programs", programs);
            model.addAttribute("instructorName", instructor.getFirstName() + " " + instructor.getLastName());

            return "instructor/instructor-dashboard";
        }

        return "redirect:/home";
    }

    // Load the front desk dashboard
    @GetMapping("/front-desk-dashboard")
    public String frontDeskDashboard() {
        return "front-desk/front-desk-dashboard"; // Redirects to the front desk dashboard template
    }

    // Load the login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // Load the account registration page
    @GetMapping("/register")
    public String showAccountRegistrationPage(Model model) {
        RegistrationRequest registrationDto = new RegistrationRequest();
        model.addAttribute("user", registrationDto);
        return "register";
    }

    // Handle registration form submission, and redirect to appropriate page if successful
    @PostMapping("/register/save")
    public String register(@ModelAttribute("user") RegistrationRequest registrationDto) {
        System.out.println("Processing registration...");
        try {
            userService.registerUser(registrationDto);
            return "redirect:/login?success";
        } catch (IllegalStateException e) {
            return "redirect:/register?error";
        }
    }

    // Load the programs page
    @GetMapping("/programs")
    public String showProgramsPage(Model model) {
        // Fetching the list of available programs
        List<Program> availablePrograms = programService.findUpcomingPrograms();
        // And the associated session name, which contains each indiviudal class/their date
        List<ProgramSession> availableSessions = programSessionService.getAllSessionsWithUpcomingProgramsOnly();
        model.addAttribute("availablePrograms", availablePrograms);
        model.addAttribute("availableSessions", availableSessions);
        List<Program> allPrograms = availableSessions.stream()
            .flatMap(session -> session.getPrograms().stream())
            .collect(Collectors.toList());

        model.addAttribute("programEnrollmentMap", programService.getEnrollmentCounts(allPrograms));

        return "programs";
    }

    // Get the PDF of the user help manual
    @GetMapping("/help")
    public ResponseEntity<Resource> getUserManual() throws IOException {
        Path pdfPath = Paths.get("src/main/resources/static/images/UserManual.pdf");
        Resource resource = new UrlResource(pdfPath.toUri());

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource);
    }

}
