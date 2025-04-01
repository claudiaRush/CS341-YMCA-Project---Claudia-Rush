package com.ymca.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ymca.models.Staff;
import com.ymca.repositories.StaffRepository;

//Handle login and Staff data retrieval
@Service
public class StaffService {

    @Autowired
    private StaffRepository staffRepository;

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

        if (staff.isPresent()) {
            // Compare hashed password
            if (passwordEncoder.matches(password, staff.get().getPassword())) {
                return staff;
            }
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
}
