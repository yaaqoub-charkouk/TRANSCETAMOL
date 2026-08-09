package transcetamol.medical.controllers;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import transcetamol.medical.dto.ConsultationResponse;
import transcetamol.medical.dto.PatientMedicalFolderResponse;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.services.MedicalFolderService;
import org.springframework.data.domain.Pageable;
import java.util.UUID;


@RestController
@RequestMapping("/api/medical/folders")
@RequiredArgsConstructor // only for final and @NotNull fields
public class MedicalFolderController {

    private final MedicalFolderService medicalFolderService;

//    public MedicalFolderController(MedicalFolderService medicalFolderService) {
//        this.medicalFolderService = medicalFolderService;
//    }


    // only authenticated patien can call this !!
    @GetMapping("/me")
    public PatientMedicalFolderResponse getMyMedicalFolder(
            @AuthenticationPrincipal Jwt jwt) {

        UUID patientId = UUID.fromString(
                jwt.getClaimAsString("userId")
        );

        return medicalFolderService.getPatientMedicalFolder(patientId);
    }


    @GetMapping("/me/consultations")
    public Page<ConsultationResponse>   getMyConsultations(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable) {

        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));

        return medicalFolderService.getPatientConsultations(userId, pageable);
    }


}
