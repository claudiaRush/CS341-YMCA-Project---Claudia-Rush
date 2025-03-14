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
@Table(name = "class") // Maps to 'class' table in MySQL
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    @Column(name = "class_id")  // Maps to 'ClassId' column
    private int classId;

    @Column(name = "class_name")
    private String className;

    @Column(name = "class_category")
    private String classCategory;

    @Column(name = "class_date")
    private LocalDate classDate;

    @Column(name = "location")
    private String location;

    @Column(name = "time")
    private LocalTime time;

    @Column(name = "member_fee")
    private double memberFee;

    @Column(name = "non_member_fee")
    private double nonMemberFee;

    @Column(name = "prerequisites")
    private String prerequisites;

    @Column(name = "description")
    private String description;

    @Column(name = "capacity")
    private int capacity;
}
