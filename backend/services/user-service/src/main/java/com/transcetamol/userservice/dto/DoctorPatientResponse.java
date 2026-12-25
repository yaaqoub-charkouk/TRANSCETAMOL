package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import com.transcetamol.userservice.models.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DoctorPatientResponse {

    private UUID doctorId;
    private UUID patientId;
    private String patientFirstName;
    private String patientLastName;
    private UUID patientProfilePictureId;
    private Integer patientAge;
    private Gender patientGender;
    private Boolean primaryDoctor;
    private DoctorPatientStatus status;
    private LocalDateTime assignedAt;
}
