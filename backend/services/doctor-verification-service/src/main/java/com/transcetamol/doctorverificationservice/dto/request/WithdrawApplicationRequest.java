package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WithdrawApplicationRequest {

    @Size(max = 500)
    private String reason;
}