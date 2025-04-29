package com.ymca.dto;
import lombok.Data;

@Data
public class RegistrationRequestDTO {
    private Integer ownerId;           // the user who owns the account
    private Integer participantId;     // this could be user or dependent
    private String participantType;    // either "user" or "dependent"
    private Integer classId;

}
