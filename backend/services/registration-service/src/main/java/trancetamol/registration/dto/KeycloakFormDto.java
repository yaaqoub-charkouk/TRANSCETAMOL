package trancetamol.registration.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Setter
@Getter
public class KeycloakFormDto{
      private String username;
      private String email;
      private String firstName;
      private String lastName;
      private Boolean enabled;
      private Boolean emailVerified;

}