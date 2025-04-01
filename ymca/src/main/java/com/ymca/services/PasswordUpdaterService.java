// package com.ymca.services;

// import java.util.List;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// import com.ymca.models.Staff;
// import com.ymca.repositories.StaffRepository;

// @Service
// public class PasswordUpdaterService {

//     @Autowired
//     private StaffRepository staffRepository;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     public void updatePasswords() {
//         List<Staff> staffList = staffRepository.findAll();  // Fetch all staff records
//         for (Staff staff : staffList) {
//             if (!staff.getPassword().startsWith("$2a$")) {  // Check if password is not hashed with BCrypt
//                 String encodedPassword = passwordEncoder.encode(staff.getPassword());  // Hash the password
//                 staff.setPassword(encodedPassword);  // Update the password field
//                 staffRepository.save(staff);  // Save the updated staff record
//                 System.out.println("Updated password for: " + staff.getStaffUsername());  // Log the update
//             }
//         }
//     }
// }
