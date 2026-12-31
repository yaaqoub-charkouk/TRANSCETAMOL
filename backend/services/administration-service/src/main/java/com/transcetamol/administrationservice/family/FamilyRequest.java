package com.transcetamol.administrationservice.family;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.UUID;
import com.transcetamol.administrationservice.family.FamilyDtos.*;

@Entity
@Table(name="family_requests", indexes={@Index(name="idx_family_parent", columnList="parent_id"),
        @Index(name="idx_family_status", columnList="status")})
@Getter @Setter @NoArgsConstructor
public class FamilyRequest {
    @Id private UUID id;
    @Column(nullable=false) private UUID parentId;
    private String parentFirstName;
    private String parentLastName;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Type type;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status;
    @Column(length=100) private String firstName;
    @Column(length=100) private String lastName;
    private LocalDate dateOfBirth;
    @Enumerated(EnumType.STRING) private Relationship relationship;
    private UUID proofFileId;
    private UUID childId;
    @Column(length=2000) private String reason;
    @Column(nullable=false) private Instant submittedAt;
    @Column(nullable=false) private boolean confirmLastResponsible;
    private UUID adminId;
    private Instant decidedAt;
    @Enumerated(EnumType.STRING) private Action decision;
    @Column(length=2000) private String rejectionReason;
    @Transient private String reviewerName;
    @Transient private String proofFileName;
}
