package com.ymca.services;

import java.util.Optional;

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

        return staff.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
    }

    
}
