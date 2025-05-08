/* CONTRIBUTORS: Claudia Rush */
package com.ymca.services;

import java.util.Optional;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ymca.models.Staff;
import com.ymca.models.User;
import com.ymca.repositories.StaffRepository;
import com.ymca.repositories.UserRepository;

/* Custom implementation of Spring Security's UserDetailsService, 
 * responsible for loading user-specific data during authentication for both users and staff
*/
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;

    public CustomUserDetailsService(StaffRepository staffRepository, UserRepository userRepository) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
    }

    /* Help with login: Check if the username belongs to Staff or just User 
    throw exception if the account is marked inactive */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Staff> staff = staffRepository.findByStaffUsername(username);
        if (staff.isPresent()) {
            if ("inactive".equalsIgnoreCase(staff.get().getAccountStatus())) {
            throw new DisabledException("Staff account is inactive");
            }
            return staff.get();
        }

        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            if ("inactive".equalsIgnoreCase(user.get().getAccountStatus())) {
                throw new DisabledException("User account is inactive");
            }
            return user.get();
        }

        throw new UsernameNotFoundException("User not found: " + username);
    }
}