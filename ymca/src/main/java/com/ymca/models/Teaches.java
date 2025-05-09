/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// The Teaches entity is defined here and mapped to the associated database table
@Entity
@Getter
@Setter
@Table(name = "teaches")
@JsonIgnoreProperties({"program", "staff"})
public class Teaches {

    @EmbeddedId
    private TeachesId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("classId")
    @JoinColumn(name = "ClassId", referencedColumnName = "ClassId")
    private Program program;


    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("staffId")
    @JoinColumn(name = "InstructorId", referencedColumnName = "StaffId")
    private Staff staff;

    @JsonBackReference
    public Program getProgram() {
        return program;
    }

}
