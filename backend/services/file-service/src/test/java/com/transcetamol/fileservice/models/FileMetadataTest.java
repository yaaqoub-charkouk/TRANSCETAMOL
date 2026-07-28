package com.transcetamol.fileservice.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class FileMetadataTest {

    @Test
    void defaultConstructor_createsEmptyEntity() {
        FileMetadata metadata = new FileMetadata();

        assertThat(metadata.getId()).isNull();
        assertThat(metadata.getCategory()).isNull();
        assertThat(metadata.getVersion()).isEqualTo(1);
        assertThat(metadata.getStatus()).isEqualTo(FileStatus.ACTIVE);
        assertThat(metadata.getUploadedBy()).isNull();
        assertThat(metadata.getUploadedAt()).isNull();
    }

    @Test
    void parameterizedConstructor_setsAllFields() {
        UUID id = UUID.randomUUID();
        UUID uploader = UUID.randomUUID();

        FileMetadata metadata = new FileMetadata(
            FileCategory.MEDICAL_RECORD, 3, "stored-file.pdf",
            "original-file.pdf", "application/pdf", ".pdf",
            2048L, "/storage/2026/07/file.pdf", "sha256hash",
            FileStatus.ACTIVE, uploader
        );

        assertThat(metadata.getCategory()).isEqualTo(FileCategory.MEDICAL_RECORD);
        assertThat(metadata.getVersion()).isEqualTo(3);
        assertThat(metadata.getStoredFilename()).isEqualTo("stored-file.pdf");
        assertThat(metadata.getOriginalFilename()).isEqualTo("original-file.pdf");
        assertThat(metadata.getMimeType()).isEqualTo("application/pdf");
        assertThat(metadata.getExtension()).isEqualTo(".pdf");
        assertThat(metadata.getSize()).isEqualTo(2048L);
        assertThat(metadata.getStoragePath()).isEqualTo("/storage/2026/07/file.pdf");
        assertThat(metadata.getChecksum()).isEqualTo("sha256hash");
        assertThat(metadata.getStatus()).isEqualTo(FileStatus.ACTIVE);
        assertThat(metadata.getUploadedBy()).isEqualTo(uploader);
    }

    @Test
    void prePersist_setsUploadedAt() {
        FileMetadata metadata = new FileMetadata(
            FileCategory.OTHER, 1, "stored.pdf",
            "original.pdf", "application/pdf", ".pdf",
            100L, "/path", "checksum",
            FileStatus.ACTIVE, UUID.randomUUID()
        );

        metadata.onCreate();

        assertThat(metadata.getUploadedAt()).isNotNull();
        assertThat(metadata.getUploadedAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    void setters_getters_workCorrectly() {
        FileMetadata metadata = new FileMetadata();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        metadata.setId(id);
        metadata.setCategory(FileCategory.PRESCRIPTION);
        metadata.setVersion(5);
        metadata.setStoredFilename("stored.pdf");
        metadata.setOriginalFilename("rx.pdf");
        metadata.setMimeType("application/pdf");
        metadata.setExtension(".pdf");
        metadata.setSize(512L);
        metadata.setStoragePath("/storage/rx.pdf");
        metadata.setChecksum("abc123");
        metadata.setStatus(FileStatus.ARCHIVED);
        metadata.setUploadedBy(UUID.randomUUID());
        metadata.setUploadedAt(now);
        metadata.setArchivedAt(now);
        metadata.setRestoredAt(now);
        metadata.setDeletedAt(now);

        assertThat(metadata.getId()).isEqualTo(id);
        assertThat(metadata.getCategory()).isEqualTo(FileCategory.PRESCRIPTION);
        assertThat(metadata.getVersion()).isEqualTo(5);
        assertThat(metadata.getStoredFilename()).isEqualTo("stored.pdf");
        assertThat(metadata.getOriginalFilename()).isEqualTo("rx.pdf");
        assertThat(metadata.getMimeType()).isEqualTo("application/pdf");
        assertThat(metadata.getExtension()).isEqualTo(".pdf");
        assertThat(metadata.getSize()).isEqualTo(512L);
        assertThat(metadata.getStoragePath()).isEqualTo("/storage/rx.pdf");
        assertThat(metadata.getChecksum()).isEqualTo("abc123");
        assertThat(metadata.getStatus()).isEqualTo(FileStatus.ARCHIVED);
        assertThat(metadata.getUploadedAt()).isEqualTo(now);
        assertThat(metadata.getArchivedAt()).isEqualTo(now);
        assertThat(metadata.getRestoredAt()).isEqualTo(now);
        assertThat(metadata.getDeletedAt()).isEqualTo(now);
    }

    @Test
    void fileCategory_allValues() {
        FileCategory[] categories = FileCategory.values();

        assertThat(categories).hasSize(9);
        assertThat(categories).containsExactly(
            FileCategory.MEDICAL_RECORD,
            FileCategory.PRESCRIPTION,
            FileCategory.LAB_RESULT,
            FileCategory.IMAGING,
            FileCategory.IDENTIFICATION,
            FileCategory.INSURANCE,
            FileCategory.CONSENT_FORM,
            FileCategory.REPORT,
            FileCategory.OTHER
        );
    }

    @Test
    void fileCategory_valueOf_works() {
        assertThat(FileCategory.valueOf("MEDICAL_RECORD")).isEqualTo(FileCategory.MEDICAL_RECORD);
        assertThat(FileCategory.valueOf("PRESCRIPTION")).isEqualTo(FileCategory.PRESCRIPTION);
        assertThat(FileCategory.valueOf("OTHER")).isEqualTo(FileCategory.OTHER);
    }

    @Test
    void fileStatus_allValues() {
        FileStatus[] statuses = FileStatus.values();

        assertThat(statuses).hasSize(3);
        assertThat(statuses).containsExactly(
            FileStatus.ACTIVE,
            FileStatus.ARCHIVED,
            FileStatus.DELETED
        );
    }

    @Test
    void fileStatus_valueOf_works() {
        assertThat(FileStatus.valueOf("ACTIVE")).isEqualTo(FileStatus.ACTIVE);
        assertThat(FileStatus.valueOf("ARCHIVED")).isEqualTo(FileStatus.ARCHIVED);
        assertThat(FileStatus.valueOf("DELETED")).isEqualTo(FileStatus.DELETED);
    }

    @Test
    void nullableFields_areNullByDefault() {
        FileMetadata metadata = new FileMetadata();

        assertThat(metadata.getArchivedAt()).isNull();
        assertThat(metadata.getRestoredAt()).isNull();
        assertThat(metadata.getDeletedAt()).isNull();
    }

    @Test
    void statusTransitions_activeToArchived() {
        FileMetadata metadata = new FileMetadata(
            FileCategory.OTHER, 1, "stored.pdf",
            "original.pdf", "application/pdf", ".pdf",
            100L, "/path", "checksum",
            FileStatus.ACTIVE, UUID.randomUUID()
        );

        metadata.setStatus(FileStatus.ARCHIVED);
        metadata.setArchivedAt(LocalDateTime.now());

        assertThat(metadata.getStatus()).isEqualTo(FileStatus.ARCHIVED);
        assertThat(metadata.getArchivedAt()).isNotNull();
    }

    @Test
    void statusTransitions_archivedToActive() {
        FileMetadata metadata = new FileMetadata(
            FileCategory.OTHER, 1, "stored.pdf",
            "original.pdf", "application/pdf", ".pdf",
            100L, "/path", "checksum",
            FileStatus.ARCHIVED, UUID.randomUUID()
        );

        metadata.setStatus(FileStatus.ACTIVE);
        metadata.setRestoredAt(LocalDateTime.now());
        metadata.setArchivedAt(null);

        assertThat(metadata.getStatus()).isEqualTo(FileStatus.ACTIVE);
        assertThat(metadata.getRestoredAt()).isNotNull();
        assertThat(metadata.getArchivedAt()).isNull();
    }
}
