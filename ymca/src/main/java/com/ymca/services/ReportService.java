package com.ymca.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.models.Enrollment;
import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.TeachesRepository;
import com.ymca.repositories.UserRepository;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final ProgramRepository programRepository;

    public ReportService(ProgramRepository programRepository) {
        this.programRepository = programRepository;
    }

    // public void generateReport() {
    //     LocalDate cutoff = LocalDate.now().minusMonths(6);
    //     String cutoffStr = cutoff.toString();
    //     Set<Object[]> names = programRepository.findUserNamesEnrolledSince(cutoffStr);
    //     Set<Object[]> dependentNames = programRepository.findDependentNamesEnrolledSince(cutoffStr);

    //     // process the names
    // }
}

