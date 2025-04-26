package com.ymca.models;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class EnrollmentId implements Serializable {

    @Column(name = "ClassId")
    private Integer classId;

    @Column(name = "UserId")
    private Integer userId;

    @Column(name = "DependentId")
    private Integer dependentId;

    public EnrollmentId() {}

    public EnrollmentId(Integer userId, Integer classId, Integer dependentId) {
        this.classId = classId;
        this.userId = userId;
        this.dependentId = dependentId;
    }
}
