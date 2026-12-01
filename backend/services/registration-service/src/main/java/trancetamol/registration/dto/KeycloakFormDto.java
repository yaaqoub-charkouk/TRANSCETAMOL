package trancetamol.registration.dto;


import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class KeycloakFormDto{
      private String username;
      private String email;
      private String firstName;
      private String lastName;
      private Boolean enabled;
      private Boolean emailVerified;

}