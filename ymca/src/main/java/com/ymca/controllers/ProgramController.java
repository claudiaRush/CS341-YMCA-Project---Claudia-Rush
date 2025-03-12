package com.ymca.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ymca.models.Program;
import com.ymca.services.ProgramService;

@RestController
@RequestMapping("/programs")
public class ProgramController {

    @Autowired
    private ProgramService programService;

    // Endpoint to get a program by ID
    @GetMapping("/{classId}")
    public Program getProgram(@PathVariable int classId) {
        return programService.getProgram(classId);
    }

    // Endpoint to get all programs
    @GetMapping("/")
    public List<Program> getAllPrograms() {
        return programService.getAllPrograms();
    }
}
