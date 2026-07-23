package com.transcetamol.fileservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class FileMetadataResponse {

    private UUID id;
    private String originalName;
    private String contentType;
    private Long size;
    private UUID ownerId;
    private LocalDateTime createdAt;
    private String downloadUrl;

    public FileMetadataResponse() {}

    public FileMetadataResponse(UUID id, String originalName, String contentType,
                                Long size, UUID ownerId, LocalDateTime createdAt,
                                String downloadUrl) {
        this.id = id;
        this.originalName = originalName;
        this.contentType = contentType;
        this.size = size;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.downloadUrl = downloadUrl;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public UUID getOwnerId() { return ownerId; }
    public void setOwnerId(UUID ownerId) { this.ownerId = ownerId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
}
