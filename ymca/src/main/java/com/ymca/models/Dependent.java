/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// The Dependent entity is defined here and mapped to the associated database table
@Entity
@Getter
@Setter
@Table(name="dependent")
public class Dependent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DependentId")
    private Integer dependentId;

    @ManyToOne
    @JoinColumn(name = "UserId", nullable = false)  // Foreign key in DB
    private User user;

    @Column(name = "FirstName", nullable = false)
    private String firstName;

    @Column(name = "LastName", nullable = false)
    private String lastName;

    @Column(name = "BirthDate", nullable = false)
    private String birthdate;

    @Column(name = "Membership", nullable = false)
    private boolean member;

    @Column(name = "IsActive", nullable = false)
    private boolean active;

    public String getMembershipStatus() {
        return member ? "Yes" : "No";
    }    

}
