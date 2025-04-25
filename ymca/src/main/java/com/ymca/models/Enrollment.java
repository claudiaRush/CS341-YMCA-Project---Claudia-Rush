package com.ymca.models;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Enrollment {

    @EmbeddedId
    private EnrollmentId id;

    @ManyToOne
    @MapsId("classId")
    @JoinColumn(name = "ClassId")
    private Program program;

    // @ManyToOne
    // @MapsId("userId")
    // @JoinColumn(name = "UserId")
    // private User user;

    @Column(name = "HasPassed")
    private boolean passed;

}
