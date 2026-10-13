package trancetamol.registration.form;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UpdatePasswordForm {
        String userName;
        String currentPassword;
        String newPassword;
        String confirmPassword;
}
