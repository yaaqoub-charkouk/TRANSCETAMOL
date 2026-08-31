package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class BatchDoctorAccessStatusRequest {

    @NotEmpty
    @Size(min = 1, max = 100)
    private List<UUID> doctorUserIds;
}