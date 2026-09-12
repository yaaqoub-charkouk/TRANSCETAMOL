package transcetamol.medical.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;



@Getter
@Setter
@Entity
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Medical Folder relationship
    @ManyToOne
    @JoinColumn(name = "medical_folder_id", nullable = false)
    private MedicalFolder medicalFolder;

    // Doctor is from User Service
    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ConsultationStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false)
    private ConsultationMode mode;

    @Column(name = "chief_complaint")
    private String chiefComplaint;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // relationship

    // 1 : 1
    @OneToOne(mappedBy = "consultation")
    private ClinicalAssessment clinicalAssessment;

    // 1 : 1
    @OneToOne(mappedBy = "consultation")
    private DoctorNote doctorNote;

    // 1 : N
    @OneToMany(mappedBy = "consultation")
    private List<Diagnosis> diagnoses;

    // 1 : 0..1
    @OneToOne(mappedBy = "consultation")
    private Prescription prescription;

    // 1 : N
    @OneToMany(mappedBy = "consultation")
    private List<TreatmentEvent> treatmentEvents;
}