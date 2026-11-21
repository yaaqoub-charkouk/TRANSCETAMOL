package transcetamol.medical.controllers.internal;


import com.nimbusds.jwt.JWT;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import transcetamol.medical.dto.internal.CreatePatientMedicalFolderResponse;
import transcetamol.medical.dto.internal.UpdateBloodGroupRequest;
import transcetamol.medical.services.internal.InternalMedicalFolderService;

import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/medical-folders")
public class InternalMedicalFolderController {

    private final InternalMedicalFolderService internalMedicalFolderService;

    // TESTED : it works
    // todo: create medical folder just after registration
    @PostMapping("/{patientId}")
    public ResponseEntity<CreatePatientMedicalFolderResponse> createPatientMedicalFolder(
            @PathVariable UUID patientId
    ) {

        CreatePatientMedicalFolderResponse response =
                internalMedicalFolderService.createPatientMedicalFolder(patientId);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // put to complete the medical folder after the profile completion
    // add blood information in the medical folder
    @PutMapping("/{patientId}/blood-group")
    public ResponseEntity<Void> updateBloodGroup(
            @PathVariable UUID patientId,
            @Valid @RequestBody UpdateBloodGroupRequest request
    ) {
        internalMedicalFolderService.updateBloodGroup(
                patientId,
                request
        );

        return ResponseEntity.noContent().build();
    }
}