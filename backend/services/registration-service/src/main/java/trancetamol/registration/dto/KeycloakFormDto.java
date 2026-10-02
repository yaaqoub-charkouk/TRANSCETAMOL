package trancetamol.registration.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Setter
public class KeycloakFormDto{
    String username;
      String email;
      String firstName;
      String lastName;
      boolean enabled;
      boolean emailVerified;

}