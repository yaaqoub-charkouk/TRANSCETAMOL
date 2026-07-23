package com.transcetamol.fileservice.controller;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping
    public ResponseEntity<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") UUID ownerId) {
        FileUploadResponse response = fileService.upload(file, ownerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID ownerId) {
        Resource resource = fileService.download(id, ownerId);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
            .body(resource);
    }

    @GetMapping("/{id}/metadata")
    public ResponseEntity<FileMetadataResponse> getMetadata(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID ownerId) {
        FileMetadataResponse response = fileService.getMetadata(id, ownerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<FileMetadataResponse>> listFiles(
            @RequestHeader("X-User-Id") UUID ownerId) {
        List<FileMetadataResponse> files = fileService.listFiles(ownerId);
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID ownerId) {
        fileService.delete(id, ownerId);
        return ResponseEntity.noContent().build();
    }
}
