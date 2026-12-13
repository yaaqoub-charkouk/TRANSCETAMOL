package com.transcetamol.userservice.controller;
import com.transcetamol.userservice.dto.CareDtos.*;
import com.transcetamol.userservice.security.FamilyServiceCaller;
import com.transcetamol.userservice.service.AppointmentCareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController
@RequestMapping("/internal/care")
@RequiredArgsConstructor
public class InternalCareController {
    private final AppointmentCareService care;
    private final FamilyServiceCaller caller;
    @PutMapping("/appointments/{appointmentId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void appointment(@PathVariable UUID appointmentId, @Valid @RequestBody Appointment request, @AuthenticationPrincipal Jwt jwt) {
        caller.appointment(jwt);
        care.update(appointmentId, request);
    }
    @PutMapping("/consultations/{consultationId}/established") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void consultation(@PathVariable UUID consultationId, @Valid @RequestBody Consultation request, @AuthenticationPrincipal Jwt jwt) {
        caller.medical(jwt);
        care.establish(consultationId, request);
    }
}
