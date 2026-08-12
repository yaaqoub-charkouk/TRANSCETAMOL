package transcetamol.medical.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import transcetamol.medical.models.Consultation;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "doctor_notes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorNote {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(
            name = "consultation_id",
            nullable = false,
            unique = true
    )
    private Consultation consultation;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}