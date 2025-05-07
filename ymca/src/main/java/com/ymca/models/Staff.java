package com.ymca.models;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "staff") // Maps to 'staff' table in SQLite
public class Staff implements UserDetails{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    @Column(name = "StaffId", updatable = false, nullable = false)
    private Integer staffId;

    @Column(name = "StaffEmail", nullable = false, unique = true)
    private String staffEmail;
    
    @Column(name = "StaffUsername", nullable = false, unique = true)
    private String staffUsername;

    @Column(name = "StaffPassword", nullable = false, length = 100)
    private String password;

    @Column(name = "FirstName", nullable = false)
    private String firstName;

    @Column(name = "LastName", nullable = false)
    private String lastName;

    @Column(name = "Role", nullable = false)
    private String role;

    @Column(name = "Birthdate", nullable = false) //store as yyyy-mm-dd
    private String birthdate;

    @Column(name = "AccountStatus")
    private String accountStatus = "active"; // default

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public boolean isInstructor() {
        return "Instructor".equalsIgnoreCase(role);
    }

    public boolean isFrontDesk() {
        return "Desk".equalsIgnoreCase(role);
    }

    public LocalDate getBirthdate() {
        return LocalDate.parse(this.birthdate);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

    @Override
    public String getUsername() {
        return staffUsername;
    }

    @OneToMany(mappedBy = "staff", fetch = FetchType.LAZY)
    @JsonBackReference
    private List<Teaches> teaches;

    public void setStaffPassword(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setStaffPassword'");
    }

    public String isActive() {
        return accountStatus;
    }
    
    public void setActive(String active) {
        this.accountStatus = "active";
    }  
}
