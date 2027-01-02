
package trancetamol.registration.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import trancetamol.registration.dto.AdminAccessRequest;
import trancetamol.registration.dto.AdminUpdateUserRequest;
import trancetamol.registration.form.RegistrationForm;
import trancetamol.registration.service.KeycloakAdminService;
import trancetamol.registration.service.RegistrationService;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/registration/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final RegistrationService registrationService;
    private final KeycloakAdminService keycloakAdminService;

    private static final Set<String> CREATABLE_ROLES =
            Set.of("PATIENT", "DOCTOR_APPLICANT", "SECRETARY");

    @PostMapping
    public ResponseEntity<Object> createUser(
            @Valid @RequestBody RegistrationForm request
    ) {
        String role = String.valueOf(request.getRole());

        if (!CREATABLE_ROLES.contains(role)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Role cannot be assigned through this endpoint"
            ));
        }

        return registrationService.createUser(request);
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<Void> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody AdminUpdateUserRequest request
    ) {
        keycloakAdminService.adminUpdateUser(userId, request);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{userId}/access")
    public ResponseEntity<Object> changeAccess(
            @PathVariable String userId,
            @Valid @RequestBody AdminAccessRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        keycloakAdminService.adminChangeAccess(
                userId,
                request,
                jwt.getSubject()
        );

        return ResponseEntity.ok(Map.of(
                "enabled", request.enabled(),
                "reason", request.reason()
        ));
    }
}
