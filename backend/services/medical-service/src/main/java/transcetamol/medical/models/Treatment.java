package transcetamol.medical.models;

import lombok.Getter;
import transcetamol.medical.enums.TreatmentStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Entity
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Each treatment belongs to one medical folder
    @ManyToOne
    @JoinColumn(name = "medical_folder_id", nullable = false)
    private MedicalFolder medicalFolder;

    // Each treatment originates from one consultation
    @ManyToOne
    @JoinColumn(name = "originating_consultation_id", nullable = false)
    private Consultation originatingConsultation;

    // A treatment may be linked to one diagnosis
    @ManyToOne
    @JoinColumn(name = "diagnosis_id")
    private Diagnosis diagnosis;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TreatmentStatus status;

    @Column(name = "current_instructions")
    private String currentInstructions;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
