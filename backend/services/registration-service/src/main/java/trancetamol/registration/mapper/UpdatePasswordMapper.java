package trancetamol.registration.mapper;

import org.springframework.stereotype.Component;
import trancetamol.registration.dto.UpdatePasswordDto;
import trancetamol.registration.form.UpdatePasswordForm;

@Component
public class UpdatePasswordMapper {

    public UpdatePasswordDto toDto(UpdatePasswordForm updatePasswordForm){
        return UpdatePasswordDto
                .builder()
                .userName(updatePasswordForm.getUserName())
                .currentPassword(updatePasswordForm.getCurrentPassword())
                .newPassword(updatePasswordForm.getNewPassword())
                .confirmation(updatePasswordForm.getConfirmPassword())
                .build();
    }
}
