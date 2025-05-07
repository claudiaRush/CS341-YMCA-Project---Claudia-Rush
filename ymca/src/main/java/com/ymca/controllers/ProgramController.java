package com.ymca.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
//@RequestMapping("/programs")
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

    @GetMapping("/addProgram")
    public String showProgramForm() {
        return "admin/admin-dashboard"; //the page that the form goes on (for now)
    }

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

            System.out.println("Received: " + date + ", " + className);

            programService.createProgram(program, instructorId); // Save each date separately
        }

        redirectAttributes.addFlashAttribute("success", "Successfully added the program(s)!");
        return "redirect:/admin-dashboard";
    }

    @GetMapping("/check-conflict")
    @ResponseBody
    public boolean checkConflict(@RequestParam String location, @RequestParam String date, @RequestParam String time) {
        return programService.checkTimeConflict(location, date, time);
    }

    // @GetMapping("/upcoming-programs")
    // public String getUpcomingPrograms(Model model) {
    //     List<Program> availablePrograms = programService.findUpcomingPrograms();
    //     List<ProgramSession> availableSessions = programSessionService.getAllSessionsWithUpcomingProgramsOnly();
    //     model.addAttribute("availablePrograms", availablePrograms);
    //     model.addAttribute("availableSessions", availableSessions);
        
    //     // Flatten the programs from all sessions
    //     List<Program> allPrograms = availableSessions.stream()
    //         .flatMap(session -> session.getPrograms().stream())
    //         .collect(Collectors.toList());

    //     return "admin-dashboard";
    // }

    @PutMapping("/programs/{sessionId}/cancel")
    public ResponseEntity<String> cancelProgram(@PathVariable Integer sessionId) {
        //programService.cancelProgram(classId);
        programSessionService.cancelAllClassesUnderSession(sessionId);
        return ResponseEntity.ok("Class cancelled successfully.");
    }

}
