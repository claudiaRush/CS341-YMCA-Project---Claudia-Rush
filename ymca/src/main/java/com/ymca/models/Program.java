package com.ymca.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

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
@Table(name = "class")
@JsonIgnoreProperties({"teaches"})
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
    private String time;

    @Column(name = "Date")
    private String classDate;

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

    @OneToMany(mappedBy = "program", fetch = FetchType.EAGER)
    @JsonManagedReference 
    private List<Teaches> teaches;
    

    public void setInstructorName(String string) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
