package transcetamol.medical.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.DiagnosisStatus;
import transcetamol.medical.enums.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
@Entity
public class Diagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @Column(name = "code")
    private String code;

    @Column(name = "label", nullable = false)
    private String label;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DiagnosisStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity")
    private SeverityLevel severity;

    @Column(name = "is_primary", nullable = false)
    private boolean primary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
