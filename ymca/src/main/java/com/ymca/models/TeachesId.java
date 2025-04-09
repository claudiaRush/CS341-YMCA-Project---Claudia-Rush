package com.ymca.models;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;


@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class TeachesId implements Serializable {

    private Integer classId;
    private Integer staffId;

}
