package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectVerificationApplicationRequest {

    @NotBlank
    @Size(min = 10, max = 2000)
    private String reason;
}