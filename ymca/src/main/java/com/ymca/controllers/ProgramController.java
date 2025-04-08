package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ymca.models.Program;
import com.ymca.services.ProgramService;

@Controller
//@RequestMapping("/programs")
public class ProgramController {

    @Autowired
    private ProgramService programService;

    // Endpoint to get a program by ID
    @GetMapping("/programs/{classId}")
    @ResponseBody
    public Program getProgram(@PathVariable Integer classId) {
        System.out.println("getting info from class Id...");
        return programService.getProgram(classId);
    }

    // Endpoint to get all programs
    @GetMapping("/programs")
    public List<Program> getAllPrograms() {
        return programService.getAllPrograms();
    }

    @GetMapping("/addProgram")
    public String showProgramForm() {
        return "admin-dashboard"; //the page that the form goes on
    }

    @PostMapping("/addProgram")
    public String addProgram(@RequestParam("className") String className,
                             @RequestParam("description") String description,
                             @RequestParam("classCategory") String category,
                             @RequestParam("classDate") List<LocalDate> dates, // Multiple dates
                             @RequestParam("time") LocalTime startTime,
                             @RequestParam("location") String location,
                             @RequestParam("memberFee") double memberFee,
                             @RequestParam("nonMemberFee") double nonMemberFee,
                             @RequestParam("prerequisites") String prerequisites,
                             @RequestParam("capacity") int capacity,
                             Model model) {

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        // for (LocalDate date : dates) {
        //     boolean hasConflict = programService.checkTimeConflict(date.format(dateFormatter), startTime.format(timeFormatter), location);
        //     if (hasConflict) {
        //         // If there is a conflict, add an error message to the model
        //         model.addAttribute("conflictError", "A class already exists at the selected date, time, and location. Please choose a different schedule.");
        //         return "admin-dashboard"; // Return to the same page with the error message
        //     }
        // }

        for (LocalDate date : dates) {
            Program program = new Program();
            program.setClassName(className);
            program.setDescription(description);
            program.setClassCategory(category);
            program.setClassDate(date.format(dateFormatter));
            program.setTime(startTime.format(timeFormatter));
            program.setLocation(location);
            program.setMemberFee(memberFee);
            program.setNonMemberFee(nonMemberFee);
            program.setPrerequisites(prerequisites);
            program.setCapacity(capacity);

            System.out.println("Received: " + date + ", " + className);

            programService.createProgram(program); // Save each date separately
        }

        return "redirect:/admin-dashboard"; // Redirect to admin page
    }

    @GetMapping("/check-conflict")
    @ResponseBody
    public boolean checkConflict(@RequestParam String location, @RequestParam String date, @RequestParam String time) {
        System.out.println("Checking for time conflicts...");
        return programService.checkTimeConflict(location, date, time);
    }

    @GetMapping("/upcoming-programs")
    @ResponseBody
    public List<Program> getUpcomingPrograms() {
        return programService.findUpcomingPrograms();
    }

    @GetMapping("/class-details")
    public String classDetailsPage() {
        return "class-details"; // will resolve to class-details.html
    }
}
