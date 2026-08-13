package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.ConsultationMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "doctor_profiles", indexes = {
    @Index(name = "idx_doctors_specialty", columnList = "specialty_id"),
    @Index(name = "idx_doctors_consultation_mode", columnList = "consultation_mode"),
    @Index(name = "idx_doctors_experience", columnList = "years_experience")
})
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "specialty_id")
    private UUID specialtyId;

    @Column(name = "license_number", unique = true, length = 100)
    private String licenseNumber;

    @Column(name = "years_experience")
    private Integer yearsExperience;

    @Column(name = "biography", columnDefinition = "TEXT")
    private String biography;

    @Column(name = "office_address", length = 255)
    private String officeAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "consultation_mode")
    private ConsultationMode consultationMode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DoctorProfile(UUID userId) {
        this.userId = userId;
    }

    public DoctorProfile(UUID userId, UUID specialtyId, String licenseNumber,
                         Integer yearsExperience, String biography, String officeAddress,
                         ConsultationMode consultationMode) {
        this.userId = userId;
        this.specialtyId = specialtyId;
        this.licenseNumber = licenseNumber;
        this.yearsExperience = yearsExperience;
        this.biography = biography;
        this.officeAddress = officeAddress;
        this.consultationMode = consultationMode;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
