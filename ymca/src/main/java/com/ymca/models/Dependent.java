package com.ymca.models;

import java.time.LocalDate;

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
    private boolean isMember;

    @Column(name = "IsActive", nullable = false)
    private boolean isActive;

}
