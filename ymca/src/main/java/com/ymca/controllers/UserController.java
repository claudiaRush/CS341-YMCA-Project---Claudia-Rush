/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import com.ymca.models.ProgramSession;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.ProgramSessionRepository;
import com.ymca.services.EnrollmentService;
import com.ymca.services.ProgramService;
import com.ymca.services.ProgramSessionService;
import com.ymca.services.UserService;
import com.ymca.dto.ClassRegistrationRequestDTO;
import com.ymca.models.RegistrationInfo;
import com.ymca.repositories.TeachesRepository;

@Controller
@RequestMapping("/user")
/* The User Controller handles user-related endpoints, 
such as login, retrieving user schedules, class registration, and managing dependents */
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProgramService programService;
    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private ProgramSessionService programSessionService;
    @Autowired
    private ProgramSessionRepository programSessionRepository;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private DependentRepository dependentRepository;

    @Autowired
    private TeachesRepository teachesRepository;

    // Helper to retrive the user that's logged in
    @ModelAttribute("currentUser")
    public User getCurrentUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName()).orElse(null);
    }

    // Get user by ID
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

    // Display the user dashboard when the user logs in
    @GetMapping("/user-dashboard")
    public String userDashboard(@ModelAttribute("currentUser") User user, Model model,
            @RequestParam(required = false) String success,
            @RequestParam(required = false) String error) {

        // Fetching the list of available programs/program sessions
        List<Program> availablePrograms = programService.findUpcomingPrograms();
        List<ProgramSession> availableSessions = programSessionService.getAllSessionsWithUpcomingProgramsOnly();

        // Flatten the list of sessions to get enrollment
        List<Program> allPrograms = availableSessions.stream()
                .flatMap(session -> session.getPrograms().stream())
                .collect(Collectors.toList());

        // Adding program detail attributes to the model
        model.addAttribute("availablePrograms", availablePrograms);
        model.addAttribute("availableSessions", availableSessions);
        model.addAttribute("programEnrollmentMap", programService.getEnrollmentCounts(allPrograms));

        // Fetch upcoming registered programs
        List<Map<String, Object>> registeredPrograms = userService.getUpcomingProgramsForUserAndDependents(user.getUsername());
        model.addAttribute("registeredPrograms", registeredPrograms);

        // Fetch cancelled programs
        List<Program> cancelledPrograms = userService.getCancelledPrograms(user.getUsername());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now();

        List<Program> upcomingCancelledPrograms = cancelledPrograms.stream()
                .filter(program -> {
                    try {
                        LocalDate date = LocalDate.parse(program.getClassDate(), formatter);
                        return !date.isBefore(today);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());

        model.addAttribute("cancelledPrograms", upcomingCancelledPrograms);
        List<Integer> cancelledProgramIds = cancelledPrograms.stream()
                .map(Program::getClassId)
                .collect(Collectors.toList());
        model.addAttribute("cancelledProgramIds", cancelledProgramIds);

        model.addAttribute("username", user.getUsername());

        if (success != null) model.addAttribute("success", success);
        if (error != null) model.addAttribute("registrationError", error);

        return "user/user-dashboard";
    }

    // Display the class registration page
    @GetMapping("/register-class")
    public String showClassRegistrationPage(@RequestParam("id") int sessionId,
        @ModelAttribute("currentUser") User user, Model model) {

        List<Program> programs = programRepository.findByProgramSession_SessionId(sessionId);
        if (programs.isEmpty())
            return "error-page";

        Program firstProgram = programs.get(0);
        ProgramSession session = programSessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return "error-page";
        }

        List<Dependent> dependents = dependentRepository.findByUser(user)
                .stream()
                .filter(Dependent::isActive)
                .toList();

        Staff instructor = teachesRepository.findById_ClassId(firstProgram.getClassId())
                .stream()
                .findFirst()
                .map(Teaches::getStaff)
                .orElse(null);

        model.addAttribute("programs", programs);
        model.addAttribute("sessionName", session.getSessionName());
        model.addAttribute("startDate", session.getStartDate());
        model.addAttribute("endDate", session.getEndDate());
        model.addAttribute("days", session.getWeekDays());
        model.addAttribute("program", firstProgram);
        model.addAttribute("user", user);
        model.addAttribute("dependents", dependents);
        model.addAttribute("instructor", instructor);
        model.addAttribute("sessionId", sessionId);

        return "user/register-class";
    }

    // Handle the actual registration of the user for the class
    @PostMapping("/register")
    public String registerUserForProgram(@ModelAttribute ClassRegistrationRequestDTO request,
            RedirectAttributes redirectAttributes) {
        try {
            String error = enrollmentService.registerParticipantToProgram(request);

            if (error != null) {
                redirectAttributes.addFlashAttribute("error", error);
                return "redirect:/user/user-dashboard";
            }

            redirectAttributes.addFlashAttribute("success",
                    "Registration successful! Please visit the front desk to pay the class fee.");
            return "redirect:/user/user-dashboard";

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "An error occurred during registration.");
            return "redirect:/user/user-dashboard";
        }
    }

    // Request to check for registration conflicts before the user registers for a class
    @GetMapping("/check-conflict")
    @ResponseBody
    public Map<String, Object> checkConflict(@ModelAttribute ClassRegistrationRequestDTO request) {

        String result = enrollmentService.checkConflictOnly(request);

        Map<String, Object> response = new HashMap<>();
        response.put("conflict", result != null);
        if (result != null) {
            response.put("message", result);
        }
        return response;
    }

    // Shows the program details before the user decides to unregister
    @GetMapping("/user-class-details")
    public String showClassDetails(@RequestParam("sessionId") Integer sessionId,
            @RequestParam("participantId") Integer participantId,
            @RequestParam("participantType") String participantType, Model model) {

        Optional<ProgramSession> optionalSession = programSessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) {
            return "redirect:/user/my-schedule";
        }

        ProgramSession session = optionalSession.get();
        List<Program> programs = programRepository.findByProgramSession(session);
        if (programs.isEmpty()) {
            return "redirect:/user/my-schedule";
        }
        Program program = programs.get(0);

        boolean isMember = false; // default to false to initialize
        String participantName = null;

        if ("user".equals(participantType)) {
            Optional<User> optUser = userService.getUserById(participantId);
            if (optUser.isPresent()) {
                User user = optUser.get();
                participantName = user.getFirstName() + " " + user.getLastName();
                isMember = user.isMember();
            }
        } else if ("dependent".equals(participantType)) {
            Optional<Dependent> optDependent = dependentRepository.findById(participantId);
            if (optDependent.isPresent()) {
                Dependent dependent = optDependent.get();
                participantName = dependent.getFirstName() + " " + dependent.getLastName();
                isMember = dependent.isMember();
            }
        }

        List<Teaches> teachesList = teachesRepository.findById_ClassId(program.getClassId());
        Staff instructor = teachesList.isEmpty() ? null : teachesList.get(0).getStaff();

        model.addAttribute("programSession", session);
        model.addAttribute("program", program);
        model.addAttribute("participantName", participantName);
        model.addAttribute("participantId", participantId);
        model.addAttribute("participantType", participantType);
        model.addAttribute("instructor", instructor);
        model.addAttribute("isMember", isMember);

        return "user/user-class-details";
    }

    // Request to handle the actual unregistration of a user
    @GetMapping("/unregister")
    public String unregisterUserFromProgram(@RequestParam("sessionId") Integer sessionId,
            @RequestParam(value = "dependentId", required = false) Integer dependentId,
            @ModelAttribute("currentUser") User user, RedirectAttributes redirect) {

        String username = user.getUsername();

        boolean removed = enrollmentService.unregisterFromSession(username, sessionId, dependentId);

        String message = removed 
        ? (dependentId == null ? "You have been unregistered from the class. Please visit the front desk for your refund."
            : "The dependent has been unregistered from the class. Please visit the front desk for your refund.")
        : "Could not remove registration.";

        redirect.addAttribute(removed ? "success" : "error", message);
        return "redirect:/user/user-dashboard";
    }

    // Display the user account details page
    @GetMapping("/account-details")
    public String viewUserAccount(@ModelAttribute("currentUser") User user, Model model) {

        Optional<User> optionalUser = userService.findByUsername(user.getUsername());

        if (optionalUser.isPresent()) {
            User foundUser = optionalUser.get();
            model.addAttribute("user", foundUser);

            List<Dependent> dependents = dependentRepository.findByUser(foundUser)
                    .stream()
                    .filter(Dependent::isActive)
                    .collect(Collectors.toList());
            model.addAttribute("dependents", dependents);

        }
        return "user/account-details";
    }

    // Handle add dependents functionality
    @PostMapping("/add-dependent")
    public String addDependent(@ModelAttribute Dependent dependent, @ModelAttribute("currentUser") User user,
            RedirectAttributes redirectAttributes) {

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

    // Soft delete dependents when a user removes them
    @PostMapping("/remove-dependent") 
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

    // Display the My Schedule page
    @GetMapping("/my-schedule")
    public String showMySchedule(@ModelAttribute("currentUser") User user, Model model) {
        
        List<RegistrationInfo> allRegistrations = userService.getAllRegisteredPrograms(user.getUsername());

        // group individual class sessions together
        Map<String, RegistrationInfo> grouped = new LinkedHashMap<>();
        for (RegistrationInfo info : allRegistrations) {
            ProgramSession session = info.getSession();
            if (session == null)
                continue;

            String key = session.getSessionId() + "-" + info.getParticipantId();
            grouped.putIfAbsent(key, info); // keeps first encountered
        }

        model.addAttribute("registrations", new ArrayList<>(grouped.values()));
        return "user/my-schedule";
    }

}
