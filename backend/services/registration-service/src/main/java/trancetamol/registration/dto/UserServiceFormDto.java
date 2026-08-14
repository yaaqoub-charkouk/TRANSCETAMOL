package trancetamol.registration.dto;

import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Component
public class UserServiceFormDto {
    
    private String userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String role = "PATIENT";
    private boolean termsAccepted = false;
}
