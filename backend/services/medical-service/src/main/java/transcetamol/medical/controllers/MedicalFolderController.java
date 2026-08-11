package transcetamol.medical.controllers;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import transcetamol.medical.dto.allergy.AllergyResponse;
import transcetamol.medical.dto.consultation.ConsultationResponse;
import transcetamol.medical.dto.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.medical.dto.treatment.TreatmentResponse;
import transcetamol.medical.services.MedicalFolderService;
import org.springframework.data.domain.Pageable;
import java.util.UUID;


// for each registred patient . a medical folder should be created for him CHANGES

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

    @GetMapping("/me/prescriptions")
    public  Page<TreatmentResponse>  getMyTreatments(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {

        UUID    userId = UUID.fromString(jwt.getClaimAsString("userId"));

        return medicalFolderService.getPatientTreatments(userId, pageable);
    }


    @GetMapping("/me/allergies")
    public  Page<AllergyResponse>   getMyAllergies(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {

        UUID    userId = UUID.fromString(jwt.getClaimAsString("userId"));

        return medicalFolderService.getPatientAllergies(userId, pageable);
    }






}
