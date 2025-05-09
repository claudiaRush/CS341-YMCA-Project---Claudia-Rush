/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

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
import com.ymca.repositories.ProgramSessionRepository;
import com.ymca.repositories.TeachesRepository;
import com.ymca.services.ProgramService;
import com.ymca.services.ProgramSessionService;

@Controller
/* The Program Controller handles program-related actions, such as
program creation/cancellation and conflict checking */
public class ProgramController {

    @Autowired
    private ProgramService programService;
    @Autowired
    private ProgramSessionService programSessionService;
    @Autowired
    private ProgramSessionRepository programSessionRepository;
    @Autowired
    private ProgramRepository programRepository;
    @Autowired
    private TeachesRepository teachesRepository;

    // Endpoint to get a program session by ID
    @GetMapping("/program-details/{sessionId}")
    public String viewProgramDetails(@PathVariable Integer sessionId, Model model) {

        Optional<ProgramSession> optionalSession = programSessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) {
            return "redirect:/admin-dashboard";
        }

        ProgramSession session = optionalSession.get();
        List<Program> programs = programRepository.findByProgramSession(session);
        if (programs.isEmpty()) {
            return "redirect:/user/my-schedule";
        }
        Program program = programs.get(0);

        List<Teaches> teachesList = teachesRepository.findById_ClassId(program.getClassId());
        Staff instructor = teachesList.isEmpty() ? null : teachesList.get(0).getStaff();
        model.addAttribute("instructor", instructor);

        model.addAttribute("programSession", session);
        model.addAttribute("program", program);

        return "admin/class-details";
    }

    // Add a program and save it to the database
    @PostMapping("/addProgram")
    public String addProgram(@RequestParam("className") String className,
                             @RequestParam("description") String description,
                             @RequestParam("classCategory") String category,
                             @RequestParam("classDate") List<LocalDate> dates,
                             @RequestParam("startDate") String startDate,
                             @RequestParam("endDate") String endDate,
                             @RequestParam("daysOfWeek") List<String> daysOfWeek,
                             @RequestParam("time") LocalTime startTime,
                             @RequestParam("location") String location,
                             @RequestParam("memberFee") double memberFee,
                             @RequestParam("nonMemberFee") double nonMemberFee,
                             @RequestParam("prerequisite") String prerequisite,
                             @RequestParam("capacity") int capacity,
                             @RequestParam("instructorId") Integer instructorId,
                             RedirectAttributes redirectAttributes){

        ProgramSession session = new ProgramSession();
        session.setSessionName(className);
        session.setStartDate(startDate);
        session.setEndDate(endDate);
        session.setWeekDays(String.join(",", daysOfWeek));
        ProgramSession savedSession = programSessionRepository.save(session);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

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
            program.setPrerequisites(prerequisite);
            program.setCapacity(capacity);
            program.setProgramSession(savedSession);

            programService.createProgram(program, instructorId); // Save each date separately
        }

        redirectAttributes.addFlashAttribute("success", "Successfully added the program(s)!");
        return "redirect:/admin-dashboard";
    }

    // Check for any date/time/location conflicts when the admin adds a class
    @GetMapping("/check-conflict")
    @ResponseBody
    public boolean checkConflict(@RequestParam String location, @RequestParam String date, @RequestParam String time) {
        return programService.checkTimeConflict(location, date, time);
    }

    // Soft delete a program when cancelled
    @PutMapping("/programs/{sessionId}/cancel")
    public ResponseEntity<String> cancelProgram(@PathVariable Integer sessionId) {
        programSessionService.cancelAllClassesUnderSession(sessionId);
        return ResponseEntity.ok("Class cancelled successfully.");
    }

}
