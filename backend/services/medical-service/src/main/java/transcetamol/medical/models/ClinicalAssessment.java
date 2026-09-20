package transcetamol.medical.models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
@Entity
public class ClinicalAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID        id;

    // relationship with consultation : a clinical assessment can not exist without a consultation
    @OneToOne
    @JoinColumn(name = "consultation_id", nullable = false, unique = true)
    private Consultation consultation;

    @Column(name = "subjective_notes")
    private String  subjectiveNotes; // patient reported symptoms and complaints

    @Column(name = "objective_findings")
    private String  objectiveFindings;

    @Column(name = "assessment_summary")
    private String assessmentSummary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
