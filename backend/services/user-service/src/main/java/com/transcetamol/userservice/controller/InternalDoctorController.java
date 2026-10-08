package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/internal/doctors")
public class InternalDoctorController {

    private final UserService userService;

    public InternalDoctorController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/summaries")
    public ResponseEntity<List<DoctorSummaryResponse>> getDoctorSummaries(
            @Valid @RequestBody DoctorSummaryBatchRequest request) {
        return ResponseEntity.ok(userService.getDoctorSummaries(request.getDoctorIds()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorProfileResponse> getDoctorProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getInternalDoctorProfile(id));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> doctorExists(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.doctorExists(id));
    }

    @GetMapping("/{doctorId}/patients/{patientId}/active")
    public ResponseEntity<Boolean> isDoctorPatientRelationshipActive(
            @PathVariable UUID doctorId, @PathVariable UUID patientId) {
        return ResponseEntity.ok(userService.isDoctorPatientRelationshipActive(doctorId, patientId));
    }
}
