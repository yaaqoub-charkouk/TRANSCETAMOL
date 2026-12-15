package com.transcetamol.userservice.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "family_approvals")
@Getter @Setter @NoArgsConstructor
public class FamilyApproval {
    @Id private UUID requestId;
    @Column(nullable = false) private UUID childId;
    @Column(nullable = false, length = 64) private String fingerprint;
    public FamilyApproval(UUID requestId, UUID childId, String fingerprint) {
        this.requestId = requestId;
        this.childId = childId;
        this.fingerprint = fingerprint;
    }
}
