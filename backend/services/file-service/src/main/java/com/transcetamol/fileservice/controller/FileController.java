package com.transcetamol.fileservice.controller;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.models.FileCategory;
import com.transcetamol.fileservice.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") UUID uploadedBy,
            @RequestParam(value = "category", defaultValue = "OTHER") FileCategory category,
            @RequestParam(value = "version", defaultValue = "1") Integer version) {
        FileUploadResponse response = fileService.upload(file, uploadedBy, category, version);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> download(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        Resource resource = fileService.download(id, uploadedBy);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
            .body(resource);
    }

    @GetMapping("/{id}/metadata")
    public ResponseEntity<FileMetadataResponse> getMetadata(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        FileMetadataResponse response = fileService.getMetadata(id, uploadedBy);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/archive")
    public ResponseEntity<Void> archive(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        fileService.archive(id, uploadedBy);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restore(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        fileService.restore(id, uploadedBy);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/delete")
    public ResponseEntity<Void> deleteByUser(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        fileService.deleteByUser(id, uploadedBy);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/admin")
    public ResponseEntity<Void> deleteByAdmin(
            @PathVariable UUID id,
            @RequestHeader("X-User-Role") String userRole) {
        fileService.deleteByAdmin(id, userRole);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        fileService.delete(id, uploadedBy);
        return ResponseEntity.noContent().build();
    }
}
