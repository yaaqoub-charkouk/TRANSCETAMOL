package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RevokeDoctorRequest {

    @NotBlank
    @Size(min = 10, max = 2000)
    private String reason;

    @NotBlank
    @Pattern(regexp = "^REVOKE$", message = "confirmPassword must exactly equal 'REVOKE'")
    private String confirmation;
}
