package transcetamol.medical.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.VaccinationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;



@Getter
@Setter
@Entity
public class Vaccination {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Each vaccination belongs to one medical folder
    @ManyToOne
    @JoinColumn(name = "medical_folder_id", nullable = false)
    private MedicalFolder medicalFolder;

    // A vaccination may originate from one consultation
    @ManyToOne
    @JoinColumn(name = "source_consultation_id")
    private Consultation sourceConsultation;

    @Column(name = "vaccine_name", nullable = false)
    private String vaccineName;

    @Column(name = "dose_number")
    private Integer doseNumber;

    @Column(name = "administration_date")
    private LocalDate administrationDate;

    @Column(name = "next_due_date")
    private LocalDate nextDueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private VaccinationStatus status;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
