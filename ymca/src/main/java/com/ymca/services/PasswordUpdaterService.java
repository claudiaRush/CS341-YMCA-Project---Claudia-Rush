// package com.ymca.services;

// import java.util.List;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// import com.ymca.models.Staff;
// import com.ymca.models.User;
// import com.ymca.repositories.StaffRepository;
// import com.ymca.repositories.UserRepository;

// import jakarta.transaction.Transactional;

// @Service
// public class PasswordUpdaterService {

//     @Autowired
//     private StaffRepository staffRepository;

//     @Autowired
//     private UserRepository userRepository;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     @Transactional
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

//         List<User> userList = userRepository.findAll();  // Fetch all staff records
//         for (User user: userList) {
//             if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {  // Check if password is not hashed with BCrypt
//                 String encodedPassword = passwordEncoder.encode(user.getPassword());  // Hash the password
//                 user.setPassword(encodedPassword);  // Update the password field
//                 System.out.println("Updating password for: " + user.getEmail());

//                 userRepository.saveAndFlush(user);  // Save the updated staff record
//                 System.out.println("Updated password for: " + user.getUsername());  // Log the update
//             }
//         }
//     }
// }
