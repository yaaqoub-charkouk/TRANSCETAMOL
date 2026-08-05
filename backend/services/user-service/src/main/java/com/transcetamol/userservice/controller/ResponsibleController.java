package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import com.transcetamol.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/responsibles")
public class ResponsibleController {

    private final UserService userService;

    public ResponsibleController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/{id}/patients")
    public ResponseEntity<Void> assignPatient(
            @PathVariable UUID id,
            @RequestParam UUID patientId,
            @RequestParam ResponsibleRelationship relationship) {
        userService.assignResponsibleToPatient(id, patientId, relationship);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/patients/{patientId}")
    public ResponseEntity<Void> removePatient(
            @PathVariable UUID id,
            @PathVariable UUID patientId) {
        userService.removeResponsibleFromPatient(id, patientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/patients")
    public ResponseEntity<List<ResponsiblePatientResponse>> getResponsiblePatients(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getResponsiblePatients(id));
    }
}
