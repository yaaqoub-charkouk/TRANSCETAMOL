package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveVerificationApplicationRequest {

    @Size(max = 1000)
    private String comment;
}