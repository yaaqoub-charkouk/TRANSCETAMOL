package com.transcetamol.userservice.models;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
@Entity
@Getter @Setter @NoArgsConstructor
public class AppointmentCareGrant {
    @Id private UUID appointmentId;
    @Column(nullable = false) private UUID doctorId;
    @Column(nullable = false) private UUID patientId;
    private boolean grantsAccess;
    private long eventVersion;
}
