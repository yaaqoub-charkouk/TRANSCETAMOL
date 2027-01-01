package com.transcetamol.fileservice.controller;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/files")
public class InternalFileController {
    private final FileService files;
    private final com.transcetamol.fileservice.service.FileReadAccessService readAccess;

    // This route exposes only the current photo of an existing doctor.
    @GetMapping("/doctors/{doctorId}/profile-picture")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> doctorProfilePicture(
            @PathVariable UUID doctorId) {
        UUID fileId = readAccess.publicDoctorProfilePicture(doctorId);
        var metadata = files.getMetadata(fileId, doctorId);
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(metadata.getMimeType()))
                .header("Cache-Control", "no-store")
                .body(files.download(fileId, doctorId));
    }


    @GetMapping("/{id}/content")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> proof(
            @PathVariable UUID id, @RequestParam UUID ownerId) {
        var metadata = familyProof(id, ownerId);
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(metadata.getMimeType()))
                .header("Content-Disposition", "attachment")
                .body(files.download(id, ownerId));
    }

    @GetMapping("/{id}/proof-name")
    public java.util.Map<String, String> proofName(@PathVariable UUID id, @RequestParam UUID ownerId) {
        return java.util.Map.of("fileName", familyProof(id, ownerId).getOriginalFilename());
    }

    private FileMetadataResponse familyProof(UUID id, UUID ownerId) {
        var metadata = files.getMetadata(id, ownerId);
        if (metadata.getCategory() != com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF
                || metadata.getStatus() != com.transcetamol.fileservice.models.FileStatus.ACTIVE) {
            throw new com.transcetamol.fileservice.exception.FileNotFoundException("Active family proof not found");
        }
        return metadata;
    }

    @GetMapping("/{id}/verification-content")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> verificationContent(
            @PathVariable UUID id, @RequestParam UUID ownerId, @RequestParam String checksum) {
        var metadata = files.getMetadata(id, ownerId);
        if (metadata.getCategory() == com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF
                || metadata.getStatus() != com.transcetamol.fileservice.models.FileStatus.ACTIVE
                || !checksum.equals(metadata.getChecksum())) {
            throw new com.transcetamol.fileservice.exception.FileNotFoundException("Verification document unavailable");
        }
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(metadata.getMimeType()))
                .header("Content-Disposition", "attachment")
                .body(files.download(id, ownerId));
    }

    @GetMapping("/{id}/metadata")
    public FileMetadataResponse metadata(@PathVariable UUID id, @RequestParam UUID ownerId) {
        var metadata = files.getMetadata(id, ownerId);
        if (metadata.getCategory() == com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF) {
            throw new com.transcetamol.fileservice.exception.FileNotFoundException("Family proof requires an authorized reviewer");
        }
        return metadata;
    }
}
