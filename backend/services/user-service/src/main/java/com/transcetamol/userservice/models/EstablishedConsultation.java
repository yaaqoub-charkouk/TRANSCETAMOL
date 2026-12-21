package com.transcetamol.userservice.models;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
@Entity
@Getter @Setter @NoArgsConstructor
public class EstablishedConsultation {
    @Id private UUID consultationId;
    @Column(nullable = false) private UUID doctorId;
    @Column(nullable = false) private UUID patientId;

}
