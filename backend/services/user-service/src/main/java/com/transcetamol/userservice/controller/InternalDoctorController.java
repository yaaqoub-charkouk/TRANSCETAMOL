package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.service.DoctorProfileService;
import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.DoctorPatientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/internal/doctors")
public class InternalDoctorController {

    private final DoctorPatientService doctorPatientService;
    private final DoctorProfileService doctorProfileService;

    public InternalDoctorController(DoctorPatientService doctorPatientService,
                                    DoctorProfileService doctorProfileService) {
        this.doctorPatientService = doctorPatientService;
        this.doctorProfileService = doctorProfileService;
    }

    @PostMapping("/summaries")
    public ResponseEntity<List<DoctorSummaryResponse>> getDoctorSummaries(
            @Valid @RequestBody DoctorSummaryBatchRequest request) {
        return ResponseEntity.ok(doctorProfileService.getDoctorSummaries(request.getDoctorIds()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorProfileResponse> getDoctorProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(doctorProfileService.getInternalDoctorProfile(id));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> doctorExists(@PathVariable UUID id) {
        return ResponseEntity.ok(doctorProfileService.doctorExists(id));
    }

    @GetMapping("/{doctorId}/patients/{patientId}/active")
    public ResponseEntity<Boolean> isDoctorPatientRelationshipActive(
            @PathVariable UUID doctorId, @PathVariable UUID patientId) {
        return ResponseEntity.ok(doctorPatientService.isDoctorPatientRelationshipActive(doctorId, patientId));
    }

    @GetMapping("/{doctorId}/patients/{patientId}/chat-allowed")
    public ResponseEntity<Boolean> canChat(@PathVariable UUID doctorId, @PathVariable UUID patientId) {
        return ResponseEntity.ok(doctorPatientService.canChat(doctorId, patientId));
    }
}
