package com.ymca.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ymca.dto.RegistrationRequestDTO;
import com.ymca.models.Dependent;
import com.ymca.models.Enrollment;
import com.ymca.models.Program;
import com.ymca.models.User;
import com.ymca.repositories.DependentRepository;
import com.ymca.repositories.EnrollmentRepository;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class EnrollmentService {

    @Autowired
    private ProgramService programService;
    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DependentRepository dependentRepository;

    @Transactional
    public String registerParticipantToProgram(RegistrationRequestDTO request){
        System.out.println("Registration request: ownerId=" + request.getOwnerId() +
                   ", participantId=" + request.getParticipantId() +
                   ", participantType=" + request.getParticipantType() +
                   ", classIds=" + request.getClassIds());


        Integer ownerId = request.getOwnerId();
        Integer participantId = request.getParticipantId();
        String participantType = request.getParticipantType();
        List<Integer> classIds = request.getClassIds();

        Optional<User> ownerOpt = userRepository.findById(ownerId);
        if (ownerOpt.isEmpty()) return "Invalid user";

        User owner = ownerOpt.get();
        boolean isDependent = "dependent".equalsIgnoreCase(participantType);
        Dependent dependent = null;

        if (isDependent) {
            Optional<Dependent> optionalDependent = dependentRepository.findById(participantId);
            if (optionalDependent.isEmpty()) {
                return "Dependent not found.";
            }
            dependent = optionalDependent.get();
            if (!dependent.getUser().getUserId().equals(owner.getUserId())) {
                return "Unauthorized attempt to register this dependent.";
            }
        } else {
            if (!owner.getUserId().equals(participantId)) {
                return "Unauthorized user access.";
            }
        }
    
        for (Integer classId : classIds) {
            Program program = programService.getProgram(classId);
            if (program == null) return "Invalid program for class ID: " + classId;
    
            // Conflict check
            String conflict = checkForRegistrationConflict(participantId, classId, isDependent);
            if (conflict != null) return conflict;
    
            // Enrollment creation
            Enrollment enrollment = new Enrollment();
            enrollment.setProgram(program);
            enrollment.setUser(isDependent ? null : owner);
            enrollment.setDependent(isDependent ? dependent : null);
            enrollment.setPassed(false);
    
            System.out.println("Saving enrollment: userId=" + (owner != null ? owner.getUserId() : "null") +
                               ", dependentId=" + (dependent != null ? dependent.getDependentId() : "null") +
                               ", classId=" + classId);
            enrollmentRepository.save(enrollment);
        }
    
        return null;
    }

    public String checkConflictOnly(RegistrationRequestDTO request) {
        List<Integer> classIds = request.getClassIds();
        Integer participantId = request.getParticipantId();
        boolean isDependent = "dependent".equalsIgnoreCase(request.getParticipantType());

        for (Integer classId : classIds) {
            String conflictMessage = checkForRegistrationConflict(participantId, classId, isDependent);
            if (conflictMessage != null) {
                return conflictMessage; // Return first conflict found
            }
        }

        return null; // No conflicts
    }

    @Transactional
    public boolean unregisterUserFromProgram(String username, Integer classId, Integer dependentId) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
    
        if (optionalUser.isEmpty()) {
            System.out.println("User not found for username=" + username);
            return false;
        }

        User user = optionalUser.get();
        Optional<Enrollment> enrollment;

        if (dependentId != null) {
            // Dependent case
            enrollment = enrollmentRepository
                .findByDependent_DependentIdAndProgram_ClassId(dependentId, classId)
                .stream()
                .findFirst();
        } else {
            // User case
            enrollment = enrollmentRepository
                .findByUser_UserIdAndProgram_ClassIdAndDependentIsNull(user.getUserId(), classId)
                .stream()
                .findFirst();
        }

        if (enrollment.isPresent()) {
            enrollmentRepository.delete(enrollment.get());
            return true;
        } else {
            System.out.println("Enrollment not found for userId=" + user.getUserId() + ", classId=" + classId + ", dependentId=" + dependentId);
            return false;
        }
    }

    //Helper method to check for conflicts
    private String checkForRegistrationConflict(Integer participantId, Integer classId, boolean isDependent) {

        System.out.println("Checking conflicts for: " + participantId + " for class " + 
            classId + " isDependent? " + isDependent);
        Program program = programRepository.findByClassId(classId);
        if (program == null) return "Invalid program";

        // If participant is already enrolled
        List<Enrollment> existingEnrollments;
        if (isDependent) {
            // Check for dependent enrollment
            existingEnrollments = enrollmentRepository.findByDependent_DependentIdAndProgram_ClassId(participantId, classId);
        } else {
            // Check for user enrollment (no dependent)
            existingEnrollments = enrollmentRepository.findByUser_UserIdAndProgram_ClassIdAndDependentIsNull(participantId, classId);
        }
        if (!existingEnrollments.isEmpty()) return "You are already enrolled for this class.";

        // If there is a time conflict
        boolean timeConflict = isDependent
            ? !dependentRepository.findConflictingClassesForDependent(participantId, program.getClassDate(), program.getTime()).isEmpty()
            : !userRepository.findConflictingClassesForUser(participantId, program.getClassDate(), program.getTime()).isEmpty();
        if (timeConflict) return "You are already registered for another class at this time.";

        // If it's a capacity issue
        int enrolledCount = enrollmentRepository.countByProgram_ClassId(classId);
        if (enrolledCount >= program.getCapacity()) return "Sorry, this class is full.";

        // Prerequisite not passed
        if (program.getPrerequisites() != null && !program.getPrerequisites().isBlank()) {
            boolean passed = isDependent
            ? enrollmentRepository.hasDependentPassedPrerequisite(participantId, classId)
            : enrollmentRepository.hasUserPassedPrerequisite(participantId, classId);
            if (!passed) return "You must pass the prerequisite before enrolling.";
        }

        return null;
    }

}
