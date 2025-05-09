/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Program;
import com.ymca.models.Staff;
import com.ymca.models.Teaches;
import com.ymca.repositories.ProgramRepository;
import com.ymca.repositories.StaffRepository;
import com.ymca.repositories.TeachesRepository;

/* Handle Staff logic, including login and account registration, setting account status, 
and getting the roster for instructors */
@Service
public class StaffService {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private TeachesRepository teachesRepository;

    private final PasswordEncoder passwordEncoder;
    
    public StaffService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }

    public Optional<Staff> findByUsername(String username) {
        return staffRepository.findByStaffUsername(username);
    }

    public Optional<Staff> validateStaff(String username, String password) {
        Optional<Staff> staff = staffRepository.findByStaffUsername(username);

        if (staff.isPresent() && passwordEncoder.matches(password, staff.get().getPassword())) {
                return staff;
        }
        
        return Optional.empty();
    }

    public Staff registerStaff(Staff staff) {
        if (staffRepository.existsByStaffUsername(staff.getStaffUsername())) {
            throw new IllegalStateException("Username already exists");
        }
        String hashedPassword = passwordEncoder.encode(staff.getPassword());
        staff.setPassword(hashedPassword);
        return staffRepository.save(staff);
    }

    // Get staff by ID
    public Optional<Staff> getStaffById(int staffId) {
        return staffRepository.findByStaffId(staffId);
    }

    public void updateStaff(Staff staff) {
        staffRepository.save(staff);
    }

    public List<Program> getProgramsForInstructor(Integer staffId) {
        List<Program> programs = programRepository.findProgramsByInstructor(staffId); // Fetch programs by instructor
        for (Program program : programs) {
            List<Teaches> teachesList = teachesRepository.findById_ClassId(program.getClassId());
            String instructorName = null;
            if (!teachesList.isEmpty()) {
                Staff instructor = teachesList.get(0).getStaff();  // Get the instructor
                instructorName = instructor.getFirstName() + " " + instructor.getLastName(); // Build instructor's name
            }
        }
        return programs;
    }

    public void createStaff(Staff staff) {
        String encodedPassword = passwordEncoder.encode(staff.getPassword()); //hash password before saving
        staff.setPassword(encodedPassword);
        staffRepository.save(staff);
    }

    /* for staff manager page data */
    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public List<Staff> searchByName(String firstName, String lastName) {
        if ((firstName == null || firstName.isBlank()) && (lastName == null || lastName.isBlank())) {
            return getAllStaff();
        }
        return staffRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            firstName != null ? firstName : "", 
            lastName != null ? lastName : ""
        );
    }
    
    public void toggleActiveStatus(Integer staffId) {
        Optional<Staff> optionalUser = staffRepository.findById(staffId);
        if (optionalUser.isPresent()) {
            Staff staff = optionalUser.get();
            String currentStatus = staff.getAccountStatus();
    
            if ("active".equalsIgnoreCase(currentStatus)) {
                staff.setAccountStatus("inactive");
            } else {
                staff.setAccountStatus("active");
             }
    
             staffRepository.save(staff);
        }
    }
    
}
