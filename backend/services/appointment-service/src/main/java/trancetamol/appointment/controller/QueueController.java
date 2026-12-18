package trancetamol.appointment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import trancetamol.appointment.dto.request.QueueSessionStatusRequest;
import trancetamol.appointment.service.QueueService;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/appointment")
public class QueueController {

    private final QueueService queueService;

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/appointments/{appointmentId}/check-in")
    public ResponseEntity<Object> checkIn(
            @PathVariable UUID appointmentId
    ) {
        return queueService.checkIn(appointmentId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @GetMapping("/doctors/{doctorId}/queue")
    public ResponseEntity<Object> getQueue(
            @PathVariable UUID doctorId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return queueService.getDoctorQueue(doctorId, date);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-sessions/{sessionId}/next")
    public ResponseEntity<Object> callNext(
            @PathVariable UUID sessionId
    ) {
        return queueService.callNextPatient(sessionId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-entries/{entryId}/start-pending")
    public ResponseEntity<Object> markStartPending(
            @PathVariable UUID entryId
    ) {
        return queueService.markStartPending(entryId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-entries/{entryId}/start")
    public ResponseEntity<Object> startConsultation(
            @PathVariable UUID entryId
    ) {
        return queueService.startConsultation(entryId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-entries/{entryId}/complete")
    public ResponseEntity<Object> complete(
            @PathVariable UUID entryId
    ) {
        return queueService.completeConsultation(entryId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-entries/{entryId}/missed")
    public ResponseEntity<Object> missed(
            @PathVariable UUID entryId
    ) {
        return queueService.markMissed(entryId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PostMapping("/queue-entries/{entryId}/rejoin")
    public ResponseEntity<Object> rejoin(
            @PathVariable UUID entryId
    ) {
        return queueService.rejoinQueue(entryId);
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @PatchMapping("/queue-sessions/{sessionId}/status")
    public ResponseEntity<Object> updateStatus(
            @PathVariable UUID sessionId,
            @Valid @RequestBody QueueSessionStatusRequest request
    ) {
        return queueService.updateSessionStatus(
                sessionId,
                request.status()
        );
    }
}