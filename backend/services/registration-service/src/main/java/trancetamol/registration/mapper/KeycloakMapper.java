package trancetamol.registration.mapper;

import org.springframework.stereotype.Component;

import trancetamol.registration.dto.KeycloakFormDto;
import trancetamol.registration.form.RegistrationForm;

@Component
public class KeycloakMapper {
    
    public KeycloakFormDto toDto(RegistrationForm registrationForm){
        return KeycloakFormDto.builder()
        .firstName(registrationForm.getFirstName())
        .lastName(registrationForm.getLastName())
        .username(registrationForm.getUsername()) //ADTODO: IS IT REQUIRED??
        .email(registrationForm.getEmail())
        .enabled(true)
        .emailVerified(false)
        .build();
    }

}
