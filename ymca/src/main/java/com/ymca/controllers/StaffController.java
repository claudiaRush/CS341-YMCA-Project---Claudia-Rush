/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.services.ProgramService;
import com.ymca.services.StaffService;

/* The Staff Controller handles non-admin staff-related endpoints, 
such as login and viewing instructor roster */
@Controller
@RequestMapping("/staff")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @Autowired
    private ProgramService programService;

    // Get staff by ID
    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(@PathVariable int id) {
        Optional<Staff> staffOptional = staffService.getStaffById(id);
        return staffOptional.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // Update a staff member
    @PutMapping("/update")
    public ResponseEntity<String> updateStaff(@RequestBody Staff staff) {
        staffService.updateStaff(staff);
        return ResponseEntity.ok("Staff updated successfully");
    }

    // Display the class roster for instructor types 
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
}
