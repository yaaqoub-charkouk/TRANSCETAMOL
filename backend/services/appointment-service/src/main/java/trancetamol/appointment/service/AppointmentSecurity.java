
package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.enums.CancellationReason;

import java.util.UUID;

@RequiredArgsConstructor
@Component
public class AppointmentSecurity {

    private final UserServiceClient userServiceClient;

    private boolean hasRole(
            Authentication authentication,
            String role
    ) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_" + role)
                );
    }

    private UUID getCallerId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authentication"
            );
        }

        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user ID"
            );
        }
    }

    public boolean canManageDoctor(
            UUID doctorId,
            Authentication authentication
    ) {
        if (doctorId == null
                || authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        UUID callerId = getCallerId(jwt);

        if (hasRole(authentication, "ADMIN")) {
            return true;
        }

        if (hasRole(authentication, "DOCTOR")) {
            return callerId.equals(doctorId);
        }

        if (hasRole(authentication, "SECRETARY")) {
            return userServiceClient.isSecretaryAssignedToDoctor(
//                    callerId,
                    doctorId,
                    jwt.getTokenValue()
            );
        }

        return false;
    }

    public boolean isAppointmentPatient(
            Appointments appointment,
            Authentication authentication
    ) {
        if (appointment == null
                || authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)
                || !hasRole(authentication, "PATIENT")) {
            return false;
        }

        UUID callerId = getCallerId(jwt);
        UUID patientId = appointment.getPatientId();

        if (callerId.equals(patientId)) {
            return true;
        }

        // Only a currently approved parent can manage
        // the appointment of another patient.
        userServiceClient.requireApprovedParentChild(
                callerId,
                patientId,
                jwt.getTokenValue()
        );

        return true;
    }

    //ADTODO: keep??
    public boolean canRescheduleAppointment(
            Appointments appointment,
            Authentication authentication
    ) {
        if (appointment == null || authentication == null) {
            return false;
        }

        if (canManageDoctor(
                appointment.getDoctorId(),
                authentication
        )) {
            return true;
        }

        return isAppointmentPatient(
                appointment,
                authentication
        );
    }

    public CancellationReason authorizeCancellation(
            Appointments appointment,
            Authentication authentication
    ) {
        if (appointment == null
                || authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not authorized to cancel this appointment"
            );
        }

        UUID callerId = getCallerId(jwt);

        if (hasRole(authentication, "ADMIN")) {
            return CancellationReason.ADMIN_CANCELLED;
        }

        if (hasRole(authentication, "DOCTOR")
                && callerId.equals(appointment.getDoctorId())) {
            return CancellationReason.DOCTOR_CANCELLED;
        }

        if (hasRole(authentication, "SECRETARY")
                && userServiceClient.isSecretaryAssignedToDoctor(
//                callerId,
                appointment.getDoctorId(),
                jwt.getTokenValue()
        )) {
            return CancellationReason.SECRETARY_CANCELLED;
        }

        if (isAppointmentPatient(appointment, authentication)) {
            return CancellationReason.PATIENT_CANCELLED;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Not authorized to cancel this appointment"
        );
    }

    //ADTODO: keep??

    public CancellationReason getRejectionReason(
            Authentication authentication
    ) {
        if (hasRole(authentication, "ADMIN")) {
            return CancellationReason.ADMIN_REJECTED;
        }

        if (hasRole(authentication, "DOCTOR")) {
            return CancellationReason.DOCTOR_REJECTED;
        }

        if (hasRole(authentication, "SECRETARY")) {
            return CancellationReason.SECRETARY_REJECTED;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Not authorized to reject appointments"
        );
    }
}

//ADTODO: ADD EXCEPTIONS HANDLER
