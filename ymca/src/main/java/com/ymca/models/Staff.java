package com.ymca.models;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "staff") // Maps to 'staff' table in MySQL
public class Staff implements UserDetails{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    @Column(name = "StaffId")
    private int staffId;

    @Column(name = "StaffEmail", nullable = false, unique = true)
    private String staffEmail;
    
    @Column(name = "StaffUsername", nullable = false, unique = true)
    private String staffUsername;

    @Column(name = "StaffPassword", nullable = false)
    private String password;

    @Column(name = "FirstName", nullable = false)
    private String firstName;

    @Column(name = "LastName", nullable = false)
    private String lastName;

    // TODO: add enum
    @Column(name = "Role", nullable = false)
    private String role;

    @Column(name = "Birthdate")
    private LocalDate birthdate;

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public boolean isInstructor() {
        return "Instructor".equalsIgnoreCase(role);
    }

    public boolean isFrontDesk() {
        return "Desk".equalsIgnoreCase(role);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

    @Override
    public String getUsername() {
        return staffUsername;
    }

    @Override
    public String getPassword() {
        return password;
    }

}
