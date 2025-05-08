/* CONTRIBUTORS: Claudia Rush */
package com.ymca.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
// This DTO is for USER ACCOUNT registration
public class RegistrationRequest {
    
    private String firstName;
    
    private String lastName;
    
    private String email;

    private String birthdate;

    private String username;

    private String password;
}
    
