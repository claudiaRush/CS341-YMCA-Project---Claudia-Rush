package com.ymca.services;

import java.util.Collections;
import java.util.Optional;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ymca.models.Staff;
import com.ymca.repositories.StaffRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final StaffRepository staffRepository;

    public CustomUserDetailsService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("Attempting to load user: " + username);
        Optional<Staff> staff = staffRepository.findByStaffUsername(username);
        System.out.println("User found: " + staff.isPresent());

       Staff foundStaff = staff.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Create UserDetails object from Staff (this automatically uses the BCrypt encoded password)
        return new User(
                foundStaff.getStaffUsername(),
                foundStaff.getPassword(),  // BCrypt will be used to compare the passwords
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + foundStaff.getRole().toUpperCase()))
        );
        
    }
}
