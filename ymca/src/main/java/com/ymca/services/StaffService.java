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
        return staffRepository.findByStaffUsername(username);
    }

    public Optional<Staff> validateStaff(String username, String password) {
        return staffRepository.findByStaffUsername(username)
                .filter(staff -> staff.getPassword().equals(password));
    }

    public Staff registerStaff(Staff staff) {
        if (staffRepository.existsByStaffUsername(staff.getStaffUsername())) {
            throw new IllegalStateException("Username already exists");
        }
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
