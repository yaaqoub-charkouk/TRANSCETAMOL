package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.enums.CancellationReason;

import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
@Component()
public class AppointmentSecurity {

    private final UserServiceClient userServiceClient;

    public boolean canManageDoctor(
            UUID doctorId,
            Authentication authentication
    ) {
        if (doctorId == null ||
                authentication == null ||
                !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        UUID callerId;

        try {
            callerId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (hasRole(authentication, "ADMIN")) {
            return true;
        }

        if (hasRole(authentication, "DOCTOR")) {
            return callerId.equals(doctorId);
        }

        if (hasRole(authentication, "SECRETARY")) {
            return userServiceClient.isSecretaryAssignedToDoctor(
                    callerId,
                    doctorId,
                    jwt.getTokenValue()
            );
        }

        return false;
    }

    private boolean hasRole(
            Authentication authentication,
            String role
    ) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_" + role)
                );
    }

    //keep??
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

        UUID callerId;

        try {
            callerId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid authenticated user"
            );
        }

        if (hasRole(authentication, "ADMIN")) {
            return CancellationReason.ADMIN_CANCELLED;
        }

        if (hasRole(authentication, "DOCTOR")
                && callerId.equals(appointment.getDoctorId())) {
            return CancellationReason.DOCTOR_CANCELLED;
        }

        if (hasRole(authentication, "SECRETARY")
                && userServiceClient.isSecretaryAssignedToDoctor(
                callerId,
                appointment.getDoctorId(),
                jwt.getTokenValue()
        )) {
            return CancellationReason.SECRETARY_CANCELLED;
        }

        if (hasRole(authentication, "PATIENT")
                && callerId.equals(appointment.getPatientId())) {
            return CancellationReason.PATIENT_CANCELLED;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Not authorized to cancel this appointment"
        );
    }
    //keep??
    public boolean canRescheduleAppointment(
            Appointments appointment,
            Authentication authentication
    ) {
        if (appointment == null
                || authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        UUID callerId;

        try {
            callerId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (canManageDoctor(
                appointment.getDoctorId(),
                authentication
        )) {
            return true;
        }

        return hasRole(authentication, "PATIENT")
                && callerId.equals(appointment.getPatientId());
    }

    //ADTODO: ADD EXCEPTIONS HANDLER
    public boolean isAppointmentPatient(
            Appointments appointment,
            Authentication authentication
    ) {
        if (appointment == null
                || authentication == null
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        if (!hasRole(authentication, "PATIENT")) {
            return false;
        }

        try {
            UUID patientId = UUID.fromString(jwt.getSubject());

            return patientId.equals(appointment.getPatientId());

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}