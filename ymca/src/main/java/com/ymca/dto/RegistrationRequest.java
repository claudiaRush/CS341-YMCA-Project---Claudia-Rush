package com.ymca.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
// This is for account registration
public class RegistrationRequest {
    
    private String firstName;
    
    private String lastName;
    
    private String email;

    private String username;

    private String password;
}
    
