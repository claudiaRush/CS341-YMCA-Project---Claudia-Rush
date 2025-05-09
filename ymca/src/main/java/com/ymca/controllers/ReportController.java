/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.EnrollmentRepository;

import org.springframework.web.bind.annotation.GetMapping;

/* The Report Controller handles the report that the admin generates */
@Controller
public class ReportController {

    private final EnrollmentRepository enrollmentRepository;
    private final ProgramRepository programRepository;

    public ReportController(EnrollmentRepository enrollmentRepository,
            ProgramRepository programRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.programRepository = programRepository;
    }

    /* Display the page that the report appears on */
    @GetMapping("/report-generator")
    public String showReportGenerator(Model model) {
        model.addAttribute("startDate", "");
        model.addAttribute("endDate", "");
        model.addAttribute("reportGenerated", false);
        return "/admin/report-generator";
    }

    /* Handle submission of the report generation form */
    @PostMapping("/generate-report")
    public String generateReport(@RequestParam("startDate") String startDate,
                                @RequestParam("endDate") String endDate, 
                                Model model) {

        Set<Object[]> userNamesSet = programRepository.findUserNamesEnrolledBetween(startDate, endDate);
        List<String> userNames = userNamesSet.stream()
                                         .map(user -> user[0] + " " + user[1])
                                         .collect(Collectors.toList());

        long totalClasses = programRepository.countProgramsHeldBetween(startDate, endDate);

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("userNames", userNames);
        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("reportGenerated", true);  // Indicate that the report has been generated

        return "/admin/report-generator";
    }

}
