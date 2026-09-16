package com.transcetamol.doctorverificationservice.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class BatchDoctorAccessStatusRequest {

    @NotEmpty
    @Size(min = 1, max = 100)
    private List<UUID> doctorUserIds;

    @AssertTrue(message = "doctorUserIds must not contain duplicates")
    public boolean isUniqueDoctorIds() {
        return doctorUserIds == null || doctorUserIds.size() == Set.copyOf(doctorUserIds).size();
    }
}
