
package trancetamol.registration.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import trancetamol.registration.dto.DoctorAccessRequest;
import trancetamol.registration.service.KeycloakAdminService;

import java.util.UUID;

@RestController
@RequestMapping("/internal/auth")
@RequiredArgsConstructor
public class InternalDoctorAccessController {

    private final KeycloakAdminService keycloakAdminService;

    @PreAuthorize(
            "authentication.principal.claims['azp'] == 'doctor-verification-service'"
    )
    @PutMapping("/doctor-access/{userId}")
    public ResponseEntity<Object> changeDoctorAccess(
            @PathVariable UUID userId,
            @Valid @RequestBody DoctorAccessRequest request
    ) {
        return keycloakAdminService.changeDoctorAccess(
                userId,
                request.desiredAccess()
        );
    }
}
