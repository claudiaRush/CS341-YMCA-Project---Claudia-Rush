package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

        // TO-DO: fix
        long totalClasses = programRepository.countByClassDateAfter(cutoffDateStr);
        List<Object[]> userNames = programRepository.findUserNamesEnrolledSince(cutoffDateStr);

        List<String> fullNames = userNames.stream()
               .map(obj -> obj[0] + " " + obj[1])
               .toList();

        model.addAttribute("reportGenerated", true);
        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("userNames", fullNames);
        

        return "admin/report-generator";
    }

    // TO-DO: get dependents and users together
//     @GetMapping("/report")
// public String showReport(Model model) {
//     String cutoffDate = "2025-01-01"; // example
//     List<String> participantNames = programService.getAllParticipantNamesSince(cutoffDate);

//     model.addAttribute("participantNames", participantNames);
//     return "admin/report-generator";
// }

}
