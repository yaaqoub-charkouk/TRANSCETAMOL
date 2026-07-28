package com.transcetamol.fileservice.dto;

import com.transcetamol.fileservice.models.FileCategory;
import com.transcetamol.fileservice.models.FileStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public class FileMetadataResponse {

    private UUID id;
    private FileCategory category;
    private Integer version;
    private String originalFilename;
    private String mimeType;
    private String extension;
    private Long size;
    private String checksum;
    private FileStatus status;
    private UUID uploadedBy;
    private LocalDateTime uploadedAt;
    private LocalDateTime archivedAt;
    private LocalDateTime restoredAt;
    private LocalDateTime deletedAt;
    private String contentUrl;

    public FileMetadataResponse() {}

    public FileMetadataResponse(UUID id, FileCategory category, Integer version,
                                String originalFilename, String mimeType, String extension,
                                Long size, String checksum, FileStatus status,
                                UUID uploadedBy, LocalDateTime uploadedAt,
                                LocalDateTime archivedAt, LocalDateTime restoredAt,
                                LocalDateTime deletedAt, String contentUrl) {
        this.id = id;
        this.category = category;
        this.version = version;
        this.originalFilename = originalFilename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.checksum = checksum;
        this.status = status;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
        this.archivedAt = archivedAt;
        this.restoredAt = restoredAt;
        this.deletedAt = deletedAt;
        this.contentUrl = contentUrl;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public FileCategory getCategory() { return category; }
    public void setCategory(FileCategory category) { this.category = category; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public FileStatus getStatus() { return status; }
    public void setStatus(FileStatus status) { this.status = status; }

    public UUID getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(UUID uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public LocalDateTime getArchivedAt() { return archivedAt; }
    public void setArchivedAt(LocalDateTime archivedAt) { this.archivedAt = archivedAt; }

    public LocalDateTime getRestoredAt() { return restoredAt; }
    public void setRestoredAt(LocalDateTime restoredAt) { this.restoredAt = restoredAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public String getContentUrl() { return contentUrl; }
    public void setContentUrl(String contentUrl) { this.contentUrl = contentUrl; }
}
