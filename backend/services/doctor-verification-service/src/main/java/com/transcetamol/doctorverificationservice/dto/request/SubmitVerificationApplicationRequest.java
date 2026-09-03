package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitVerificationApplicationRequest {

    @AssertTrue(message = "declarationAccepted must be true before submitting")
    private boolean declarationAccepted;
}