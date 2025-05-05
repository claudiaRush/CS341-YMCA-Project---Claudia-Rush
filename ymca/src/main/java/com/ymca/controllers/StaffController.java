package com.ymca.controllers;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.ymca.models.Staff;
import com.ymca.models.User;
import com.ymca.services.ProgramService;
import com.ymca.services.StaffService;
import com.ymca.services.UserService;

// @RestController
// @RequestMapping("/api/staff/update")
@Controller // Use @Controller for Thymeleaf templates
@RequestMapping("/staff")
// handle login and registration requests
public class StaffController {

    @Autowired
    private StaffService staffService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProgramService programService;

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        Optional<Staff> staff = staffService.validateStaff(username, password);
        if (staff.isPresent()) {
            return ResponseEntity.ok("Login successful!");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }

    // Get staff by ID endpoint
    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(@PathVariable int id) {
        Optional<Staff> staffOptional = staffService.getStaffById(id);
        return staffOptional.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateStaff(@RequestBody Staff staff) {
        staffService.updateStaff(staff);
        return ResponseEntity.ok("Staff updated successfully");
    }

    @GetMapping("/roster/{classId}")
    public String viewRoster(@PathVariable Integer classId, Model model) {
        System.out.println("Inside viewRoster with classId: " + classId);

        Program program = programService.getProgram(classId);

        if (program != null) {

            List<String> roster = programService.getRosterForClass(classId);

            model.addAttribute("roster", roster);
            model.addAttribute("className", program.getClassName());
            model.addAttribute("classId", classId);

            return "instructor/class-roster";
        }

        return "redirect:/staff/instructor-dashboard";
    }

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

    // admin special
    @GetMapping("/manageStaff")
    public String showProgramForm() {
        return "admin/staff-manager"; // the page that the form goes on (for now)
    }

    @PostMapping("/addStaff")
    public String addStaff(@RequestParam("staffEmail") String staffEmail,
            @RequestParam("staffUsername") String staffUsername,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("role") String role,
            @RequestParam("birthdate") String birthdate,
            RedirectAttributes redirectAttributes) {

        Staff staff = new Staff();
        staff.setStaffEmail(staffEmail);
        staff.setStaffUsername(staffUsername);
        staff.setPassword("password"); // Default password
        staff.setFirstName(firstName);
        staff.setLastName(lastName);
        staff.setRole(role);
        staff.setBirthdate(birthdate);

        staffService.createStaff(staff);

        redirectAttributes.addFlashAttribute("success", "Successfully added new staff member!");
        return "redirect:/admin/staff-manager";
    }

    @Controller
    public class AdminController {

        @GetMapping("/staff-manager")
        public String showStaffManager() {
            return "admin/staff-manager"; // staff-manager.html
        }

        @GetMapping("/add-program")
        public String addProgram() {
            return "admin/add-program"; // add-program.html
        }

        @Autowired
        private UserService userService;

        @GetMapping("/user-manager")
        public String showUserManager(
                @RequestParam(value = "firstName", required = false) String firstName,
                @RequestParam(value = "lastName", required = false) String lastName,
                Model model) {

            List<User> users;

            if ((firstName != null && !firstName.isEmpty()) || (lastName != null && !lastName.isEmpty())) {
                users = userService.searchByName(firstName, lastName);
            } else {
                users = userService.getAllUsers();
            }

            model.addAttribute("users", users);
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);

            return "/admin/user-manager";
        }

        // account status
        @PostMapping("/toggle-user-status")
        public String toggleUserStatus(@RequestParam("userId") Integer userId,
                RedirectAttributes redirectAttributes) {
            userService.toggleActiveStatus(userId);
            return "redirect:/admin/user-manager";
        }
    }

    @GetMapping("/search")
    public String searchByName(@RequestParam(required = false) String firstName, 
                                @RequestParam(required = false) String lastName, 
                                Model model) {
        List<User> users = userService.searchByName(firstName, lastName);
        model.addAttribute("users", users);
        return "/admin/user-manager";  
    }
}
