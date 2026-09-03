package com.transcetamol.doctorverificationservice.dto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileMetadataSnapshot {

    private UUID id;
    private String category;
    private Integer version;
    private String originalFilename;
    private String mimeType;
    private String extension;
    private Long size;
    private String checksum;
    private String status;
    private UUID uploadedBy;
    private LocalDateTime uploadedAt;
    private LocalDateTime archivedAt;
    private LocalDateTime restoredAt;
}