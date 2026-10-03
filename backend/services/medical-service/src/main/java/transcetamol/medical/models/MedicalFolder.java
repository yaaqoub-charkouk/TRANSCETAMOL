package transcetamol.medical.models;


import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.BloodType;
import transcetamol.medical.enums.MedicalFolderStatus;
import transcetamol.medical.enums.RhFactor;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class MedicalFolder { // represent the patient in medical service

    // patient medical informations (independent)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID    id;

    @Column(name = "patient_id", nullable = false, unique = true) // one medical folder foreach patient
    private UUID patientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_type")
    private BloodType   bloodType; // must be setted after profile completion.

    @Enumerated(EnumType.STRING)
    @Column(name = "rh_factor")
    private RhFactor    rhFactor; // must be setted after profile completion.

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MedicalFolderStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime    updatedAt;


    // Medical history relationships

    @OneToMany(mappedBy = "medicalFolder")
    private List<Consultation> consultations;

    @OneToMany(mappedBy = "medicalFolder")
    private List<Vaccination> vaccinations;

    @OneToMany(mappedBy = "medicalFolder")
    private List<MedicalReport> medicalReports;

    // allergies : retrieve active ones (using indexes)
    // treatments : retrieve active ones (using indexes)


    // medical history : all CONSULTATIONS made

    // only active treatments

    // active allergies


    // vaccinations
}
