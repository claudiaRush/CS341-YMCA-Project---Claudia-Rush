package com.ymca.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ymca.models.Staff;
import com.ymca.repositories.StaffRepository;

//Handle login and Staff data retrieval
@Service
public class StaffService {

    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public Optional<Staff> findByUsername(String username) {
        return staffRepository.findByUsername(username);
    }

    public Optional<Staff> validateStaff(String username, String password) {
        return staffRepository.findByUsername(username)
                .filter(staff -> staff.getPassword().equals(password));
    }

    public Staff registerStaff(Staff staff) {
        if (staffRepository.existsByUsername(staff.getStaffUsername())) {
            throw new IllegalStateException("Username already exists");
        }
        return staffRepository.save(staff);
    }

    // Get staff by ID
    public Optional<Staff> getStaffById(int staffId) {
        return staffRepository.findById(staffId);
    }

    public void updateStaff(Staff staff) {
        staffRepository.save(staff);
    }
}
