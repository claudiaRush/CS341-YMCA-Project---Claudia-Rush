package com.ymca.controllers;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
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
import com.ymca.repositories.ProgramRepository;
import com.ymca.services.ProgramService;
import com.ymca.services.ProgramSessionService;
import com.ymca.services.UserService;
import java.nio.file.Path;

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

    @GetMapping("/home")
    public String home() {
        return "home"; // Maps to src/main/resources/templates/home.html
    }

    @GetMapping("/user-dashboard")
    public String userDashboard() {
        return "user/user-dashboard"; // Redirects to the user dashboard template
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(@RequestParam(value = "query", required = false) String query, Model model) {
        List<Program> availablePrograms = programService.findUpcomingPrograms();
        List<ProgramSession> availableSessions = programSessionService.getAllSessionsWithUpcomingProgramsOnly();
        model.addAttribute("availablePrograms", availablePrograms);
        model.addAttribute("availableSessions", availableSessions);
        
        // Flatten the programs from all sessions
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

    @GetMapping("/front-desk-dashboard")
    public String frontDeskDashboard() {
        return "front-desk/front-desk-dashboard"; // Redirects to the front desk dashboard template
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // should point to login.html
    }

    @GetMapping("/register")
    public String showAccountRegistrationPage(Model model) {
        RegistrationRequest registrationDto = new RegistrationRequest();
        model.addAttribute("user", registrationDto);
        return "register"; // should point to register.html
    }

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

        return "programs"; // should point to programs.html
    }

@GetMapping("/help")
public ResponseEntity<Resource> getUserManual() throws IOException {
    Path pdfPath = Paths.get("src/main/resources/static/images/UserManual.pdf");
    Resource resource = new UrlResource(pdfPath.toUri());

    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .body(resource);
}

}
