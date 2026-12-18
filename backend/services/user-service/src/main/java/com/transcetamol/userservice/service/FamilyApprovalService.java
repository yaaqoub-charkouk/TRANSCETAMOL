package com.transcetamol.userservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transcetamol.userservice.dto.FamilyDtos.*;
import com.transcetamol.userservice.models.*;
import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import com.transcetamol.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.MessageDigest;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class FamilyApprovalService {
    private final UserRepository users;
    private final PatientProfileRepository patients;
    private final ResponsiblePatientRepository links;
    private final ResponsiblePatientService responsiblePatients;
    private final FamilyApprovalRepository approvals;
    private final UserService userService;
    private final ObjectMapper json;

    @Transactional
    public Result apply(UUID requestId, Approval request) {
        // Serialize approvals for the same parent. The result and relationship commit together.
        users.findForUpdate(request.parentId()).orElseThrow(() -> error(NOT_FOUND, "Parent not found"));
        String fingerprint = fingerprint(request);
        var previous = approvals.findById(requestId).orElse(null);
        if (previous != null) {
            if (!previous.getFingerprint().equals(fingerprint)) throw error(CONFLICT, "Request ID already used for a different decision");
            return new Result(previous.getChildId());
        }
        if (!patients.existsByUserId(request.parentId())) throw error(BAD_REQUEST, "Parent must have a patient profile");
        UUID childId = request.childId();
        if (request.action() == Action.CREATE) {
            if (childId != null || blank(request.firstName()) || blank(request.lastName()) || request.dateOfBirth() == null
                    || !request.dateOfBirth().isBefore(java.time.LocalDate.now())) {
                throw error(BAD_REQUEST, "CREATE requires child name and a past date of birth, without childId");
            }
            requireRelationship(request.relationship());
            childId = userService.createDependentPatient(request.firstName(), request.lastName(), request.dateOfBirth());
        } else if (childId == null || childId.equals(request.parentId()) || !patients.existsByUserId(childId)) {
            throw error(BAD_REQUEST, "A different existing patient is required as childId");
        }
        users.findForUpdate(childId).orElseThrow(() -> error(NOT_FOUND, "Child not found"));
        if (request.action() == Action.REVOKE) {
            if (!link(request.parentId(), childId).anotherResponsibleRemains() && !request.confirmLastResponsible()) {
                throw error(CONFLICT, "Last responsible: explicit confirmation is required");
            }
            responsiblePatients.removeResponsibleFromPatient(request.parentId(), childId);
        } else {
            requireRelationship(request.relationship());
            responsiblePatients.assignResponsibleToPatient(request.parentId(), childId, request.relationship());
        }
        approvals.save(new FamilyApproval(requestId, childId, fingerprint));
        return new Result(childId);
    }

    public List<Candidate> candidates(String firstName, String lastName, java.time.LocalDate dateOfBirth) {
        if (blank(firstName) || blank(lastName) || dateOfBirth == null) throw error(BAD_REQUEST, "Name and date of birth are required");
        return users.findFamilyCandidates(firstName.trim(), lastName.trim(), dateOfBirth);
    }

    public Link link(UUID parentId, UUID childId) {
        var current = links.findByPatientId(childId);
        return new Link(current.stream().anyMatch(l -> l.getResponsibleId().equals(parentId)),
                current.stream().anyMatch(l -> !l.getResponsibleId().equals(parentId)));
    }

    private void requireRelationship(ResponsibleRelationship relationship) {
        if (relationship != ResponsibleRelationship.FATHER && relationship != ResponsibleRelationship.MOTHER
                && relationship != ResponsibleRelationship.GUARDIAN) throw error(BAD_REQUEST, "Use FATHER, MOTHER or GUARDIAN");
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
    private String fingerprint(Approval request) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(json.writeValueAsBytes(new Approval(request.action(), request.parentId(), request.childId(),
                            request.firstName(), request.lastName(), request.dateOfBirth(), request.relationship(), false))));
        } catch (JsonProcessingException | java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Cannot identify approval", ex);
        }
    }
    private ResponseStatusException error(org.springframework.http.HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
