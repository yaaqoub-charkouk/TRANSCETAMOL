package transcetamol.medical.models;

import jakarta.persistence.*;
import transcetamol.medical.enums.TreatmentEventType;

import java.time.LocalDateTime;
import java.util.UUID;



@Entity
public class TreatmentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "treatment_id", nullable = false)
    private Treatment treatment;

    @ManyToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private TreatmentEventType eventType;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}