package com.ymca.models;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

// TODO: update based on db names
@Entity
@Getter
//@Setter
@Table(name="dependent")
public class Dependent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private LocalDate birthdate;

    @ManyToOne
    @JoinColumn(name = "UserId", nullable = false)  // Foreign key in DB
    private User primaryUser;
}
