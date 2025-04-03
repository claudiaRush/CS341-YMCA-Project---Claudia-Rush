package com.ymca.models;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "class")
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    @Column(name = "ClassId")  // Maps to 'ClassId' column
    private Integer classId;

    @Column(name = "ClassName")
    private String className;

    @Column(name = "ClassDescription")
    private String description;

    @Column(name = "Category")
    private String classCategory;

    @Column(name = "Time")
    private LocalTime time;

    @Column(name = "Date")
    private LocalDate classDate;

    @Column(name = "Location")
    private String location;

    @Column(name = "MemberFee")
    private double memberFee;

    @Column(name = "NonMemberFee")
    private double nonMemberFee;

    @Column(name = "Prerequisite")
    private String prerequisites;

    @Column(name = "Capacity")
    private int capacity;
}
