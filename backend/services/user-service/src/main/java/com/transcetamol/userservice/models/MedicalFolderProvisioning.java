package com.transcetamol.userservice.models;

import com.transcetamol.userservice.models.enums.BloodType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "medical_folder_provisioning")
@Getter
@Setter
@NoArgsConstructor
public class MedicalFolderProvisioning {
    @Id
    private UUID userId;
    @Column(nullable = false)
    private Instant nextAttemptAt = Instant.now();
    @Column(nullable = false)
    private int attempts;
    private Instant completedAt;
    private UUID medicalFolderId;
    @Enumerated(EnumType.STRING)
    private BloodType bloodType;

    public void queueBloodType(BloodType bloodType) {
        this.bloodType = bloodType;
        this.completedAt = null;
        this.attempts = 0;
        this.nextAttemptAt = Instant.now();
    }

    public MedicalFolderProvisioning(UUID userId) { this.userId = userId; }
}
