package transcetamol.medical.models;


import jakarta.persistence.*;

import java.util.UUID;

import transcetamol.medical.enums.BloodType;
import transcetamol.medical.enums.MedicalFolderStatus;
import transcetamol.medical.enums.RhFactor;
import java.time.LocalDateTime;



@Entity
public class MedicalFolder {

    // patient medical informations (independent)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID    id;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_type")
    private BloodType   bloodType;

    @Enumerated(EnumType.STRING)
    @Column(name = "rh_factor")
    private RhFactor    rhFactor;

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




    // medical history : all CONSULTATIONS made

    // only active treatments

    // active allergies


    // vaccinations
}
