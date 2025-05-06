package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//import org.hibernate.mapping.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ymca.models.Program;
import com.ymca.models.ProgramSession;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.services.ProgramService;

import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    private final EnrollmentRepository enrollmentRepository;
    private final ProgramRepository programRepository;

    public ReportController(EnrollmentRepository enrollmentRepository,
            ProgramRepository programRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.programRepository = programRepository;
    }

@GetMapping("/report-generator")
public String generateReport(Model model) {
    LocalDate cutoffDate = LocalDate.now().minusMonths(6);
    String cutoffDateStr = cutoffDate.toString();

    long totalClasses = programRepository.countByClassDateAfter(cutoffDateStr);

    // Get both user and dependent names
    Set<Object[]> userNames = programRepository.findUserNamesEnrolledSince(cutoffDateStr);
    Set<Object[]> dependentNames = programRepository.findDependentNamesEnrolledSince(cutoffDateStr);

    Set<String> fullNames = new HashSet<>();

    // Combine user full names
    for (Object[] obj : userNames) {
        fullNames.add(obj[0] + " " + obj[1]); // user.firstName + user.lastName
    }

    // Combine dependent full names (first name from dependent, last name from user)
    for (Object[] obj : dependentNames) {
        fullNames.add(obj[0] + " " + obj[1]); // dependent.firstName + user.lastName
    }

    model.addAttribute("reportGenerated", true);
    model.addAttribute("totalClasses", totalClasses);
    model.addAttribute("userNames", fullNames);

    return "admin/report-generator";
}

}
