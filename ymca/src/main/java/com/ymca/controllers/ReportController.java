package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

//import org.hibernate.mapping.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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

// @GetMapping("/report-generator")
// public String generateReport(
//     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
//     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
//     Model model) {

//     if (endDate == null) {
//         endDate = LocalDate.now();
//     }
//     if (startDate == null) {
//         startDate = endDate.minusMonths(6);
//     }

//     String cutoffDateStr = startDate.toString();

//     long totalClasses = programRepository.countByClassDateAfter(cutoffDateStr);

//     Set<Object[]> userNames = programRepository.findUserNamesEnrolledSince(cutoffDateStr);
//     Set<Object[]> dependentNames = programRepository.findDependentNamesEnrolledSince(cutoffDateStr);

//     Set<String> fullNames = new HashSet<>();

//     for (Object[] obj : userNames) {
//         fullNames.add(obj[0] + " " + obj[1]);
//     }
//     for (Object[] obj : dependentNames) {
//         fullNames.add(obj[0] + " " + obj[1]);
//     }

//     model.addAttribute("reportGenerated", true);
//     model.addAttribute("startDate", startDate);
//     model.addAttribute("endDate", endDate);
//     model.addAttribute("totalClasses", totalClasses);
//     model.addAttribute("userNames", fullNames);

//     return "admin/report-generator";
// }

    @GetMapping("/report-generator")
    public String showReportGenerator(Model model) {
        model.addAttribute("startDate", "");
        model.addAttribute("endDate", "");
        model.addAttribute("reportGenerated", false);
        return "/admin/report-generator";
    }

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
