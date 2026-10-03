package trancetamol.registration.mapper;

import org.springframework.stereotype.Component;

import trancetamol.registration.dto.UserServiceFormDto;
import trancetamol.registration.form.RegistrationForm;


@Component
public class UserServiceMapper {
    
    public UserServiceFormDto toDto(RegistrationForm registrationForm, String userId){

        return UserServiceFormDto.builder()
            .userId(userId)
            // .username(registrationForm.getUsername())
            .email(registrationForm.getEmail())
            .firstName(registrationForm.getFirstName())
            .lastName(registrationForm.getLastName())
            .role(registrationForm.getRole())
        .build();

    }
}
