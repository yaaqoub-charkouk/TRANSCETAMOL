package transcetamol.medical.models;

import lombok.Getter;
import lombok.Setter;
import transcetamol.medical.enums.PrescriptionItemType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@Entity
public class PrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Many prescription items can belong to one prescription
    @ManyToOne
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private PrescriptionItemType type;

    @Column(name = "label", nullable = false)
    private String label;

    @Column(name = "details")
    private String details;

    @Column(name = "dosage")
    private String dosage;

    @Column(name = "dosage_unit")
    private String dosageUnit;

    @Column(name = "frequency")
    private String frequency;

    @Column(name = "duration")
    private String duration;

    @Column(name = "route")
    private String route;

    @Column(name = "quantity")
    private BigDecimal quantity;

    @Column(name = "instructions")
    private String instructions;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}