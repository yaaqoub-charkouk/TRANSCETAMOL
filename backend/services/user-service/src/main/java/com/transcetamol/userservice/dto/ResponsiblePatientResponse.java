package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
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
public class ResponsiblePatientResponse {

    private UUID responsibleId;
    private UUID patientId;
    private String patientFirstname;
    private String patientLastname;
    private ResponsibleRelationship relationship;
    private LocalDateTime assignedAt;
}
