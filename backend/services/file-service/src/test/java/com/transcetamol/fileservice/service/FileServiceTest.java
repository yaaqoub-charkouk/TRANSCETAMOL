package com.transcetamol.fileservice.service;

import com.transcetamol.fileservice.config.FileStorageProperties;
import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.models.FileCategory;
import com.transcetamol.fileservice.models.FileMetadata;
import com.transcetamol.fileservice.models.FileStatus;
import com.transcetamol.fileservice.exception.FileNotFoundException;
import com.transcetamol.fileservice.exception.FileValidationException;
import com.transcetamol.fileservice.repository.FileMetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FileServiceTest {

    private FileMetadataRepository fileMetadataRepository;
    private FileStorageProperties fileStorageProperties;
    private FileService fileService;

    @TempDir
    Path tempDir;

    private UUID userId;
    private UUID fileId;

    @BeforeEach
    void setUp() throws IOException {
        fileMetadataRepository = mock(FileMetadataRepository.class);

        fileStorageProperties = new FileStorageProperties();
        Path storageDir = tempDir.resolve("test-storage");
        Files.createDirectories(storageDir);
        fileStorageProperties.setStoragePath(storageDir.toString());
        fileStorageProperties.setMaxSize(52428800L);
        fileStorageProperties.setAllowedTypes(List.of(
            "image/jpeg", "image/png", "image/gif",
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        ));

        fileService = new FileService(fileMetadataRepository, fileStorageProperties);

        userId = UUID.randomUUID();
        fileId = UUID.randomUUID();
    }

    // ==================== UPLOAD TESTS ====================

    @Test
    void upload_validFile_returnsUploadResponse() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test-document.pdf", "application/pdf", "test content".getBytes()
        );

        FileMetadata savedMetadata = createTestMetadata(fileId, FileCategory.MEDICAL_RECORD, 1);
        savedMetadata.setOriginalFilename("test-document.pdf");
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(savedMetadata);

        FileUploadResponse response = fileService.upload(file, userId, FileCategory.MEDICAL_RECORD, 1);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(fileId);
        assertThat(response.getCategory()).isEqualTo(FileCategory.MEDICAL_RECORD);
        assertThat(response.getVersion()).isEqualTo(1);
        assertThat(response.getOriginalFilename()).isEqualTo("test-document.pdf");
        assertThat(response.getMimeType()).isEqualTo("application/pdf");
        assertThat(response.getExtension()).isEqualTo(".pdf");
        assertThat(response.getChecksum()).isNotBlank();
        assertThat(response.getMetadataUrl()).isEqualTo("/api/files/" + fileId + "/metadata");

        verify(fileMetadataRepository, times(1)).save(any(FileMetadata.class));
    }

    @Test
    void upload_defaultVersion_setsVersion1() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", "content".getBytes()
        );

        FileMetadata savedMetadata = createTestMetadata(fileId, FileCategory.OTHER, 1);
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(savedMetadata);

        FileUploadResponse response = fileService.upload(file, userId, FileCategory.OTHER, null);

        assertThat(response.getVersion()).isEqualTo(1);
    }

    @Test
    void upload_emptyFile_throwsValidationException() {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "empty.pdf", "application/pdf", new byte[0]
        );

        assertThatThrownBy(() -> fileService.upload(emptyFile, userId, FileCategory.OTHER, 1))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File is empty");
    }

    @Test
    void upload_fileExceedsMaxSize_throwsValidationException() {
        byte[] largeContent = new byte[60 * 1024 * 1024]; // 60MB
        MockMultipartFile largeFile = new MockMultipartFile(
            "file", "large.pdf", "application/pdf", largeContent
        );

        assertThatThrownBy(() -> fileService.upload(largeFile, userId, FileCategory.OTHER, 1))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File size exceeds maximum allowed size");
    }

    @Test
    void upload_disallowedFileType_throwsValidationException() {
        MockMultipartFile exeFile = new MockMultipartFile(
            "file", "malware.exe", "application/x-executable", "content".getBytes()
        );

        assertThatThrownBy(() -> fileService.upload(exeFile, userId, FileCategory.OTHER, 1))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File type not allowed");
    }

    @Test
    void upload_nullContentType_throwsValidationException() {
        MockMultipartFile noTypeFile = new MockMultipartFile(
            "file", "test.pdf", null, "content".getBytes()
        );

        assertThatThrownBy(() -> fileService.upload(noTypeFile, userId, FileCategory.OTHER, 1))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File type not allowed");
    }

    @Test
    void upload_storesFileWithCorrectChecksum() {
        byte[] content = "hello world".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", "hello.txt", "application/pdf", content
        );

        FileMetadata savedMetadata = createTestMetadata(fileId, FileCategory.REPORT, 1);
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenAnswer(invocation -> {
            FileMetadata meta = invocation.getArgument(0);
            assertThat(meta.getChecksum()).isNotBlank();
            assertThat(meta.getChecksum()).hasSize(64); // SHA-256 hex length
            return savedMetadata;
        });

        fileService.upload(file, userId, FileCategory.REPORT, 1);

        verify(fileMetadataRepository, times(1)).save(any(FileMetadata.class));
    }

    @Test
    void upload_createsYearMonthDirectory() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", "content".getBytes()
        );

        FileMetadata savedMetadata = createTestMetadata(fileId, FileCategory.OTHER, 1);
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(savedMetadata);

        fileService.upload(file, userId, FileCategory.OTHER, 1);

        Path storageDir = tempDir.resolve("test-storage");
        Path yearDir = Files.list(storageDir)
            .filter(Files::isDirectory)
            .findFirst()
            .orElseThrow();
        assertThat(yearDir.getFileName().toString()).matches("\\d{4}");

        Path monthDir = Files.list(yearDir)
            .filter(Files::isDirectory)
            .findFirst()
            .orElseThrow();
        assertThat(monthDir.getFileName().toString()).matches("\\d{2}");
    }

    // ==================== DOWNLOAD TESTS ====================

    @Test
    void download_existingFile_returnsResource() throws IOException {
        Path storedFile = tempDir.resolve("test-storage/2026/07/test-file.pdf");
        Files.createDirectories(storedFile.getParent());
        Files.writeString(storedFile, "file content");

        FileMetadata metadata = createTestMetadata(fileId, FileCategory.MEDICAL_RECORD, 1);
        metadata.setStoragePath(storedFile.toString());
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        Resource resource = fileService.download(fileId, userId);

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
    }

    @Test
    void download_fileNotFound_throwsNotFoundException() {
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.download(fileId, userId))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessageContaining("File not found or you don't have permission");
    }

    @Test
    void download_fileNotOnDisk_throwsNotFoundException() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.MEDICAL_RECORD, 1);
        metadata.setStoragePath("/nonexistent/path/file.pdf");
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        assertThatThrownBy(() -> fileService.download(fileId, userId))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessageContaining("File not found on disk");
    }

    // ==================== GET METADATA TESTS ====================

    @Test
    void getMetadata_existingFile_returnsMetadataResponse() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.PRESCRIPTION, 2);
        metadata.setUploadedBy(userId);
        metadata.setStatus(FileStatus.ACTIVE);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        FileMetadataResponse response = fileService.getMetadata(fileId, userId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(fileId);
        assertThat(response.getCategory()).isEqualTo(FileCategory.PRESCRIPTION);
        assertThat(response.getVersion()).isEqualTo(2);
        assertThat(response.getStatus()).isEqualTo(FileStatus.ACTIVE);
        assertThat(response.getUploadedBy()).isEqualTo(userId);
        assertThat(response.getContentUrl()).isEqualTo("/api/files/" + fileId + "/content");
    }

    @Test
    void getMetadata_fileNotFound_throwsNotFoundException() {
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.getMetadata(fileId, userId))
            .isInstanceOf(FileNotFoundException.class);
    }

    // ==================== ARCHIVE TESTS ====================

    @Test
    void archive_activeFile_setsArchivedStatus() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.LAB_RESULT, 1);
        metadata.setStatus(FileStatus.ACTIVE);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(metadata);

        fileService.archive(fileId, userId);

        verify(fileMetadataRepository).save(argThat(m -> {
            FileMetadata saved = (FileMetadata) m;
            return saved.getStatus() == FileStatus.ARCHIVED && saved.getArchivedAt() != null;
        }));
    }

    @Test
    void archive_alreadyArchived_throwsValidationException() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.LAB_RESULT, 1);
        metadata.setStatus(FileStatus.ARCHIVED);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        assertThatThrownBy(() -> fileService.archive(fileId, userId))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File is already archived");
    }

    @Test
    void archive_fileNotFound_throwsNotFoundException() {
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.archive(fileId, userId))
            .isInstanceOf(FileNotFoundException.class);
    }

    // ==================== RESTORE TESTS ====================

    @Test
    void restore_archivedFile_setsActiveStatus() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.IMAGING, 1);
        metadata.setStatus(FileStatus.ARCHIVED);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(metadata);

        fileService.restore(fileId, userId);

        verify(fileMetadataRepository).save(argThat(m -> {
            FileMetadata saved = (FileMetadata) m;
            return saved.getStatus() == FileStatus.ACTIVE
                && saved.getRestoredAt() != null
                && saved.getArchivedAt() == null;
        }));
    }

    @Test
    void restore_notArchived_throwsValidationException() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.IMAGING, 1);
        metadata.setStatus(FileStatus.ACTIVE);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        assertThatThrownBy(() -> fileService.restore(fileId, userId))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File is not archived");
    }

    // ==================== DELETE TESTS ====================

    @Test
    void delete_archivedFile_removesFile() throws IOException {
        Path storedFile = tempDir.resolve("test-storage/2026/07/delete-me.pdf");
        Files.createDirectories(storedFile.getParent());
        Files.writeString(storedFile, "delete me");

        FileMetadata metadata = createTestMetadata(fileId, FileCategory.OTHER, 1);
        metadata.setStatus(FileStatus.ARCHIVED);
        metadata.setStoragePath(storedFile.toString());
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        fileService.delete(fileId, userId);

        assertThat(Files.exists(storedFile)).isFalse();
        verify(fileMetadataRepository).delete(metadata);
    }

    @Test
    void delete_activeFile_throwsValidationException() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.OTHER, 1);
        metadata.setStatus(FileStatus.ACTIVE);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        assertThatThrownBy(() -> fileService.delete(fileId, userId))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("Cannot delete an active file");
    }

    // ==================== DELETE BY USER TESTS ====================

    @Test
    void deleteByUser_activeFile_setsDeletedStatus() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.REPORT, 1);
        metadata.setStatus(FileStatus.ACTIVE);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(metadata);

        fileService.deleteByUser(fileId, userId);

        verify(fileMetadataRepository).save(argThat(m -> {
            FileMetadata saved = (FileMetadata) m;
            return saved.getStatus() == FileStatus.DELETED && saved.getDeletedAt() != null;
        }));
    }

    @Test
    void deleteByUser_alreadyDeleted_throwsValidationException() {
        FileMetadata metadata = createTestMetadata(fileId, FileCategory.REPORT, 1);
        metadata.setStatus(FileStatus.DELETED);
        when(fileMetadataRepository.findByIdAndUploadedBy(fileId, userId))
            .thenReturn(Optional.of(metadata));

        assertThatThrownBy(() -> fileService.deleteByUser(fileId, userId))
            .isInstanceOf(FileValidationException.class)
            .hasMessageContaining("File is already deleted");
    }

    // ==================== DELETE BY ADMIN TESTS ====================

    @Test
    void deleteByAdmin_existingFile_removesFileAndMetadata() throws IOException {
        Path storedFile = tempDir.resolve("test-storage/2026/07/admin-delete.pdf");
        Files.createDirectories(storedFile.getParent());
        Files.writeString(storedFile, "admin delete");

        FileMetadata metadata = createTestMetadata(fileId, FileCategory.OTHER, 1);
        metadata.setStoragePath(storedFile.toString());
        when(fileMetadataRepository.findById(fileId)).thenReturn(Optional.of(metadata));

        fileService.deleteByAdmin(fileId, "ADMIN");

        assertThat(Files.exists(storedFile)).isFalse();
        verify(fileMetadataRepository).delete(metadata);
    }

    @Test
    void deleteByAdmin_fileNotFound_throwsNotFoundException() {
        when(fileMetadataRepository.findById(fileId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.deleteByAdmin(fileId, "ADMIN"))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessageContaining("File not found");
    }

    // ==================== HELPER METHODS ====================

    private FileMetadata createTestMetadata(UUID id, FileCategory category, int version) {
        FileMetadata metadata = new FileMetadata(
            category, version, "stored-" + id + ".pdf",
            "original.pdf", "application/pdf", ".pdf",
            1024L, "/storage/path/file.pdf",
            "abc123def456", FileStatus.ACTIVE, userId
        );
        metadata.setId(id);
        metadata.setUploadedAt(LocalDateTime.now());
        return metadata;
    }
}
