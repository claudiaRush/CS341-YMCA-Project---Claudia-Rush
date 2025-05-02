package com.ymca.models;

import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "class_session")
public class ProgramSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SessionId")
    private Integer sessionId;

    @Column(name = "SessionName")
    private String sessionName;

    @Column(name = "StartDate")
    private String startDate;

    @Column(name = "EndDate")
    private String endDate;

    @Column(name = "WeekDays")
    private String weekDays;

    // One session links to many program instances
    @OneToMany(mappedBy = "programSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Program> programs;
}
