package trancetamol.registration.mapper;

import lombok.Builder;
import org.springframework.stereotype.Component;
import trancetamol.registration.dto.UpdateInfoDto;
import trancetamol.registration.form.UpdateInfoForm;

@Component
public class UpdateInfoMapper {

    public UpdateInfoDto toDto(UpdateInfoForm updateInfoForm){
        return UpdateInfoDto
                .builder()
                .userName(updateInfoForm.getUserName())
                .firstName(updateInfoForm.getFirstName())
                .lastName(updateInfoForm.getLastName())
                .email(updateInfoForm.getLastName())
                .password(updateInfoForm.getPassword())
                .build();
    }
}
