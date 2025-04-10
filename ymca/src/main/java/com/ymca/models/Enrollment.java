package com.ymca.models;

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
    @JoinColumn(name = "ClassId", insertable = false, updatable = false)
    private Program program;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "UserId", insertable = false, updatable = false)
    private User user;

}
