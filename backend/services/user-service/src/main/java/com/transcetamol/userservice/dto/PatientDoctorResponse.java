package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDoctorResponse {

    private DoctorPublicResponse doctor;
    private Boolean primaryDoctor;
    private DoctorPatientStatus status;
    private LocalDateTime assignedAt;
}
