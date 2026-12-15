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

    @GetMapping("/{id}/content")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> proof(
            @PathVariable UUID id, @RequestParam UUID ownerId) {
        var metadata = files.getMetadata(id, ownerId);
        if (metadata.getCategory() != com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF
                || metadata.getStatus() != com.transcetamol.fileservice.models.FileStatus.ACTIVE) {
            throw new com.transcetamol.fileservice.exception.FileNotFoundException("Active family proof not found");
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
