package trancetamol.registration.form;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UpdateInfoForm {
    String userName;
    String email;
    String password;
    String firstName;
    String lastName;
}
