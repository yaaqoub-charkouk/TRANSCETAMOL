package transcetamol.medical.models;

import jakarta.persistence.*;
import lombok.Getter;
import transcetamol.medical.enums.MedicalReportType;

import java.time.LocalDateTime;
import java.util.UUID;




@Getter
@Entity
public class MedicalReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Each report belongs to one medical folder
    @ManyToOne
    @JoinColumn(name = "medical_folder_id", nullable = false)
    private MedicalFolder medicalFolder;

    // A report may be linked to one consultation
    @ManyToOne
    @JoinColumn(name = "consultation_id")
    private Consultation consultation;

    // External reference to the File Service
    @Column(name = "file_id", nullable = false)
    private UUID fileId;

    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private MedicalReportType documentType;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    // Reference to the uploader in the User Service
    @Column(name = "uploaded_by_user_id", nullable = false)
    private UUID uploadedByUserId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}