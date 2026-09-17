package com.transcetamol.doctorverificationservice.controller;

import com.transcetamol.doctorverificationservice.config.InternalProperties;
import com.transcetamol.doctorverificationservice.dto.request.BatchDoctorAccessStatusRequest;
import com.transcetamol.doctorverificationservice.dto.response.DoctorAccessStatusResponse;
import com.transcetamol.doctorverificationservice.dto.response.ProfessionalProfileEditabilityResponse;
import com.transcetamol.doctorverificationservice.exception.VerificationUnauthorizedException;
import com.transcetamol.doctorverificationservice.service.OutboxService;
import com.transcetamol.doctorverificationservice.service.VerificationQueryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/doctor-verifications")
public class InternalVerificationController {

    private final VerificationQueryService queryService;
    private final OutboxService outboxService;
    private final InternalProperties internalProperties;

    public InternalVerificationController(VerificationQueryService queryService,
                                          OutboxService outboxService,
                                          InternalProperties internalProperties) {
        this.queryService = queryService;
        this.outboxService = outboxService;
        this.internalProperties = internalProperties;
    }

    @GetMapping("/doctors/{doctorUserId}/access-status")
    public ResponseEntity<DoctorAccessStatusResponse> accessStatus(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-Service-Id") String serviceId) {
        requireServiceIdentity(serviceId);
        return ResponseEntity.ok(queryService.accessStatus(doctorUserId));
    }

    @PostMapping("/doctors/access-statuses")
    public ResponseEntity<List<DoctorAccessStatusResponse>> batchAccessStatus(
            @RequestHeader("X-Service-Id") String serviceId,
            @Valid @RequestBody BatchDoctorAccessStatusRequest request) {
        requireServiceIdentity(serviceId);
        return ResponseEntity.ok(queryService.batchAccessStatus(request.getDoctorUserIds()));
    }

    @GetMapping("/doctors/{doctorUserId}/professional-profile-editability")
    public ResponseEntity<ProfessionalProfileEditabilityResponse> professionalProfileEditability(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-Service-Id") String serviceId) {
        requireServiceIdentity(serviceId);
        return ResponseEntity.ok(queryService.professionalProfileEditability(doctorUserId));
    }

    @PostMapping("/doctors/{doctorUserId}/retry-access-sync")
    public ResponseEntity<DoctorAccessStatusResponse> retryAccessSync(
            @PathVariable UUID doctorUserId,
            @RequestHeader("X-Service-Id") String serviceId) {
        requireServiceIdentity(serviceId);
        outboxService.retryDoctorAccessSync(doctorUserId);
        return ResponseEntity.ok(queryService.accessStatus(doctorUserId));
    }

    private void requireServiceIdentity(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            throw new VerificationUnauthorizedException("A service identity (X-Service-Id header) is required");
        }
        if (!internalProperties.getAllowedServiceIds().contains(serviceId.trim())) {
            throw new VerificationUnauthorizedException("Unknown service identity: " + serviceId);
        }
    }
}