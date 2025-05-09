/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ymca.models.Dependent;
import com.ymca.models.Enrollment;
import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.StaffRepository;
import com.ymca.repositories.UserRepository;
import com.ymca.services.StaffService;
import com.ymca.services.UserService;


/* The admin controller is the link between the frontend and backend for admin related tasks/requests
to those tasks, such as managing staff/users/programs */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;

    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private StaffService staffService;

    @Autowired
    private DependentRepository dependentRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // Handle creation of a new staff member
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
        staff.setPassword("password"); // Default password, staff can change it later
        staff.setFirstName(firstName);
        staff.setLastName(lastName);
        staff.setRole(role);
        staff.setBirthdate(birthdate);

        staffService.createStaff(staff);

        redirectAttributes.addFlashAttribute("success", "Successfully added new staff member!");
        return "redirect:/admin/staff-manager";
    }

    // Display the "staff-manager.html" page
    @GetMapping("/staff-manager")
    public String showStaffManager(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Staff> staffList;
        if (search != null && !search.isEmpty()) {
            staffList = staffRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search, search);
        } else {
            staffList = staffRepository.findAllStaff();
        }
    
        model.addAttribute("staffList", staffList);
        model.addAttribute("search", search);
    
        return "admin/staff-manager"; // staff-manager.html
    }

    // Display the page for "add-program"
    @GetMapping("/add-program")
    public String showAddProgram() {
        return "admin/add-program"; // add-program.html
    }

    // Display the page for "user-manager"
    @GetMapping("/user-manager")
    public String showUserManager(@RequestParam(value = "search", required = false) String search, Model model) {
        List<User> users;
        if (search != null && !search.isEmpty()) {
            users = userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search, search);
        } else {
            users = userRepository.findAll();
        }

        Map<Integer, List<Program>> userEnrollments = new HashMap<>();
        for (User user : users) {
            List<Program> enrolled = userRepository.getUserSchedule(user.getUserId());
            userEnrollments.put(user.getUserId(), enrolled);
        }

        Map<Integer, List<Dependent>> userDependents = new HashMap<>();
        for (User user : users) {
            List<Dependent> dependents = dependentRepository.findByUser(user)
                    .stream()
                    .filter(Dependent::isActive)
                    .collect(Collectors.toList());
            userDependents.put(user.getUserId(), dependents);
        }
    
        model.addAttribute("users", users);
        model.addAttribute("search", search);
        model.addAttribute("userEnrollments", userEnrollments);
        model.addAttribute("userDependents", userDependents);
    
        return "admin/user-manager";
    }

    // Show the "user-enrollments" page when the admin clicks on a user in the user manager page
    @GetMapping("/user-enrollments")
    public String showUserEnrollments(@RequestParam("userId") Integer userId, Model model) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            model.addAttribute("error", "User not found");
            return "redirect:/admin/user-manager";
        }

        List<Enrollment> enrollments = enrollmentRepository.findByUser_UserId(userId);
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollments);
        return "admin/user-enrollments";
    }
    
    // Change the account status for users
    @PostMapping("/toggle-user-status")
    public String toggleUserStatus(@RequestParam("userId") Integer userId,
            RedirectAttributes redirectAttributes) {
        userService.toggleActiveStatus(userId);
        redirectAttributes.addFlashAttribute("success", "User status updated.");
        
        return "redirect:/admin/user-manager";
    }

    // Change the account status for staff members
    @PostMapping("/toggle-staff-status")
    public String toggleStaffStatus(@RequestParam("staffId") Integer staffId,
            RedirectAttributes redirectAttributes) {
        staffService.toggleActiveStatus(staffId);
        redirectAttributes.addFlashAttribute("success", "Staff status updated.");
        return "redirect:/admin/staff-manager";
    }
    
}
