package com.transcetamol.fileservice.dto;

import com.transcetamol.fileservice.models.FileCategory;
import java.time.LocalDateTime;
import java.util.UUID;

public class FileUploadResponse {

    private UUID id;
    private FileCategory category;
    private Integer version;
    private String originalFilename;
    private String mimeType;
    private String extension;
    private Long size;
    private String checksum;
    private LocalDateTime uploadedAt;
    private String metadataUrl;

    public FileUploadResponse() {}

    public FileUploadResponse(UUID id, FileCategory category, Integer version,
                              String originalFilename, String mimeType, String extension,
                              Long size, String checksum, LocalDateTime uploadedAt,
                              String metadataUrl) {
        this.id = id;
        this.category = category;
        this.version = version;
        this.originalFilename = originalFilename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.checksum = checksum;
        this.uploadedAt = uploadedAt;
        this.metadataUrl = metadataUrl;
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

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getMetadataUrl() { return metadataUrl; }
    public void setMetadataUrl(String metadataUrl) { this.metadataUrl = metadataUrl; }
}
