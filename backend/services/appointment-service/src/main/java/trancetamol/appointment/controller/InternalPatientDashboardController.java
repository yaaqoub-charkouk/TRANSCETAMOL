package trancetamol.appointment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import trancetamol.appointment.dto.dashboard.PatientDashboardResponse;
import trancetamol.appointment.service.PatientDashboardService;

import java.util.UUID;

@RestController
@RequestMapping("/internal/patients")
@RequiredArgsConstructor
public class InternalPatientDashboardController {

    private final PatientDashboardService dashboardService;

    @GetMapping("/{patientId}/dashboard")
    @PreAuthorize(
            "@patientDashboardAccess.canReadPatient(#patientId, authentication)"
    )
    public ResponseEntity<PatientDashboardResponse> getDashboard(
            @PathVariable("patientId") UUID patientId
    ) {
        return ResponseEntity.ok(
                dashboardService.getDashboard(patientId)
        );
    }
}