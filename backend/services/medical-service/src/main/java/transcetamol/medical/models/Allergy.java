package transcetamol.medical.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.AllergyClinicalStatus;
import transcetamol.medical.enums.AllergyType;
import transcetamol.medical.enums.AllergyVerificationStatus;
import transcetamol.medical.enums.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
@Entity
public class Allergy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Each allergy belongs to one medical folder
    @ManyToOne
    @JoinColumn(name = "medical_folder_id", nullable = false)
    private MedicalFolder medicalFolder;

    // An allergy may originate from one consultation
    @ManyToOne
    @JoinColumn(name = "source_consultation_id") // a doctor must confirm that allergy
    private Consultation sourceConsultation;

    // Reference to the doctor in the User Service
    @Column(name = "recorded_by_doctor_id", nullable = false)
    private UUID recordedByDoctorId;

    @Column(name = "allergen", nullable = false)
    private String allergen;

    @Enumerated(EnumType.STRING)
    @Column(name = "allergy_type", nullable = false)
    private AllergyType allergyType;

    @Column(name = "reaction", nullable = false)
    private String reaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private SeverityLevel severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "clinical_status", nullable = false)
    private AllergyClinicalStatus clinicalStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private AllergyVerificationStatus verificationStatus;

    @Column(name = "discovered_at")
    private LocalDateTime discoveredAt;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
