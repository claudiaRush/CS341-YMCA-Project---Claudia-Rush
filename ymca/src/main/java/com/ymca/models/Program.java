/* CONTRIBUTORS: Claudia Rush, rayana gottschall*/
package com.ymca.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// The Program entity is defined here and mapped to the associated database table
@Entity
@Getter
@Setter
@Table(name = "class")
@JsonIgnoreProperties({"teaches"})
public class Program{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    @Column(name = "ClassId")
    private Integer classId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SessionId")  // Foreign key for program session
    @JsonIgnore
    private ProgramSession programSession;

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

    @OneToMany(mappedBy = "program", fetch = FetchType.LAZY)
    @JsonManagedReference 
    private List<Teaches> teaches;

    @OneToMany(mappedBy = "program", fetch = FetchType.LAZY)  // Lazy loading is usually better for large datasets
    @JsonIgnore // Prevent serialization of enrollments in API responses
    private List<Enrollment> enrollments;

    public void setInstructorName(String string) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    
}
