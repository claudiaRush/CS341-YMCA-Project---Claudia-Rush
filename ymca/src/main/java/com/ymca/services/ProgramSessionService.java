package com.ymca.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.models.Program;
import com.ymca.models.ProgramSession;
import com.ymca.models.User;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.ProgramSessionRepository;
import com.ymca.repositories.UserRepository;

@Service
public class ProgramSessionService {

    @Autowired
    private ProgramSessionRepository programSessionRepository;

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public List<ProgramSession> getAllSessionsWithUpcomingProgramsOnly() {
        List<ProgramSession> all = programSessionRepository.findAll();

        // Filter out sessions with no upcoming programs
        LocalDate today = LocalDate.now();
        return all.stream()
            .filter(session -> session.getPrograms().stream()
                .anyMatch(program -> {
                    try {
                        return !LocalDate.parse(program.getClassDate()).isBefore(today);
                    } catch (Exception e) {
                        return false;
                    }
                }))
            .collect(Collectors.toList());
    }

    public ProgramSession getSessionById(Integer sessionId) {
        return programSessionRepository.findById(sessionId).get();

    }

}
