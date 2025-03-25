package com.ymca.controllers;

import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ymca.models.Staff;
import com.ymca.services.StaffService;


@RestController
@RequestMapping("/api/staff/update")
//handle login and registration requests
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Login endpoint
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password) {
        Optional<Staff> staff = staffService.validateStaff(username, password);
        return staff.map(u -> "Login successful!").orElse("Invalid username or password");
    }

    // Get staff by ID endpoint
    @GetMapping("/{id}")
    public Optional<Staff> getStaffById(@PathVariable int id) {
        return staffService.getStaffById(id);
    }

    @PutMapping("/update")
    public void updateStaff(@RequestBody Staff staff) {
        staffService.updateStaff(staff);
    }
}
