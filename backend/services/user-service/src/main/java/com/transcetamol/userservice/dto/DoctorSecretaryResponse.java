package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.DoctorSecretaryStatus;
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
public class DoctorSecretaryResponse {

    private UUID doctorId;
    private UUID secretaryId;
    private String secretaryFirstname;
    private String secretaryLastname;
    private DoctorSecretaryStatus status;
    private LocalDateTime assignedAt;
}
