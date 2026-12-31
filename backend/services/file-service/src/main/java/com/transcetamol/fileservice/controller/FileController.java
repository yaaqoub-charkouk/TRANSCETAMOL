package com.transcetamol.fileservice.controller;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.models.FileCategory;
import com.transcetamol.fileservice.service.FileService;
import com.transcetamol.fileservice.service.FileReadAccessService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    private final FileReadAccessService readAccess;

    public FileController(FileService fileService, FileReadAccessService readAccess) {
        this.readAccess = readAccess;
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            JwtAuthenticationToken authentication,
            @RequestParam(value = "category", defaultValue = "OTHER") FileCategory category,
            @RequestParam(value = "version", defaultValue = "1") Integer version) {
        FileUploadResponse response = fileService.upload(file, userId(authentication), category, version);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/users/{id}/profile-picture")
    public ResponseEntity<Resource> adminProfilePicture(@PathVariable UUID id) {
        UUID file = readAccess.adminProfilePicture(id);
        var metadata = fileService.getMetadata(file, id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(metadata.getMimeType()))
                .header("Cache-Control", "no-store")
                .body(fileService.download(file, id));
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> download(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        Resource resource = fileService.download(id, readAccess.authorizedOwner(id, authentication));
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
            .body(resource);
    }

    @GetMapping("/{id}/metadata")
    public ResponseEntity<FileMetadataResponse> getMetadata(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        FileMetadataResponse response = fileService.getMetadata(id, readAccess.authorizedOwner(id, authentication));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/archive")
    public ResponseEntity<Void> archive(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        fileService.archive(id, userId(authentication));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restore(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        fileService.restore(id, userId(authentication));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/delete")
    public ResponseEntity<Void> deleteByUser(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        fileService.deleteByUser(id, userId(authentication));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/admin")
    public ResponseEntity<Void> deleteByAdmin(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        String roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(role -> role.startsWith("ROLE_"))
                .map(role -> role.substring(5))
                .collect(Collectors.joining(","));
        fileService.deleteByAdmin(id, roles);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication) {
        fileService.delete(id, userId(authentication));
        return ResponseEntity.noContent().build();
    }

    private UUID userId(JwtAuthenticationToken authentication) {
        return UUID.fromString(authentication.getToken().getSubject());
    }
}
