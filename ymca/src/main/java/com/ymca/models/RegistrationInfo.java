/* CONTRIBUTORS: Claudia Rush */
package com.ymca.models;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// This helper class will help with finding/displaying enrollments for program SESSIONS
@Getter
@Setter
@ToString
public class RegistrationInfo {
    private Program program;
    private ProgramSession session;
    private String participantName;
    private String participantType;
    private Integer participantId;

    public RegistrationInfo(Program program, ProgramSession session, String participantName, String participantType, Integer participantId) {
        this.program = program;
        this.session = session;
        this.participantName = participantName;
        this.participantType = participantType;
        this.participantId = participantId;
    }

    public RegistrationInfo() {}
}
