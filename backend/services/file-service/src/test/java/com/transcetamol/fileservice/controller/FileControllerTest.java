package com.transcetamol.fileservice.controller;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.models.FileCategory;
import com.transcetamol.fileservice.models.FileStatus;
import com.transcetamol.fileservice.exception.FileNotFoundException;
import com.transcetamol.fileservice.exception.FileValidationException;
import com.transcetamol.fileservice.exception.GlobalExceptionHandler;
import com.transcetamol.fileservice.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FileControllerTest {

    private MockMvc mockMvc;
    private FileService fileService;

    private UUID userId;
    private UUID fileId;

    @BeforeEach
    void setUp() {
        fileService = mock(FileService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new FileController(fileService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        userId = UUID.randomUUID();
        fileId = UUID.randomUUID();
    }

    @Test
    void upload_validFile_returns200WithResponse() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", "test content".getBytes()
        );

        FileUploadResponse response = new FileUploadResponse(
            fileId, FileCategory.MEDICAL_RECORD, 1, "test.pdf",
            "application/pdf", ".pdf", 12L, "checksum123",
            LocalDateTime.now(), "/api/files/" + fileId + "/metadata"
        );

        when(fileService.upload(any(), eq(userId), eq(FileCategory.MEDICAL_RECORD), eq(1)))
            .thenReturn(response);

        mockMvc.perform(multipart("/api/files/upload")
                .file(file)
                .header("X-User-Id", userId.toString())
                .param("category", "MEDICAL_RECORD")
                .param("version", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(fileId.toString()))
            .andExpect(jsonPath("$.category").value("MEDICAL_RECORD"))
            .andExpect(jsonPath("$.originalFilename").value("test.pdf"))
            .andExpect(jsonPath("$.metadataUrl").value("/api/files/" + fileId + "/metadata"));
    }

    @Test
    void upload_emptyFile_returns400() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "empty.pdf", "application/pdf", new byte[0]
        );

        when(fileService.upload(any(), eq(userId), eq(FileCategory.OTHER), eq(1)))
            .thenThrow(new FileValidationException("File is empty"));

        mockMvc.perform(multipart("/api/files/upload")
                .file(emptyFile)
                .header("X-User-Id", userId.toString())
                .param("category", "OTHER")
                .param("version", "1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("File validation failed"))
            .andExpect(jsonPath("$.message").value("File is empty"));
    }

    @Test
    void download_existingFile_returns200WithResource() throws Exception {
        Resource resource = new ByteArrayResource("file content".getBytes());

        when(fileService.download(fileId, userId)).thenReturn(resource);

        mockMvc.perform(get("/api/files/" + fileId + "/content")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
            .andExpect(header().string("Content-Disposition", "attachment"));
    }

    @Test
    void download_fileNotFound_returns404() throws Exception {
        when(fileService.download(fileId, userId))
            .thenThrow(new FileNotFoundException("File not found"));

        mockMvc.perform(get("/api/files/" + fileId + "/content")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("File not found"));
    }

    @Test
    void getMetadata_existingFile_returns200() throws Exception {
        FileMetadataResponse response = new FileMetadataResponse(
            fileId, FileCategory.PRESCRIPTION, 2, "rx.pdf",
            "application/pdf", ".pdf", 2048L, "abc123",
            FileStatus.ACTIVE, userId, LocalDateTime.now(),
            null, null, null, "/api/files/" + fileId + "/content"
        );

        when(fileService.getMetadata(fileId, userId)).thenReturn(response);

        mockMvc.perform(get("/api/files/" + fileId + "/metadata")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(fileId.toString()))
            .andExpect(jsonPath("$.category").value("PRESCRIPTION"))
            .andExpect(jsonPath("$.version").value(2))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.contentUrl").value("/api/files/" + fileId + "/content"));
    }

    @Test
    void getMetadata_fileNotFound_returns404() throws Exception {
        when(fileService.getMetadata(fileId, userId))
            .thenThrow(new FileNotFoundException("File not found"));

        mockMvc.perform(get("/api/files/" + fileId + "/metadata")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("File not found"));
    }

    @Test
    void archive_activeFile_returns200() throws Exception {
        mockMvc.perform(put("/api/files/" + fileId + "/archive")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isOk());

        verify(fileService).archive(fileId, userId);
    }

    @Test
    void archive_alreadyArchived_returns400() throws Exception {
        doThrow(new FileValidationException("File is already archived"))
            .when(fileService).archive(fileId, userId);

        mockMvc.perform(put("/api/files/" + fileId + "/archive")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("File is already archived"));
    }

    @Test
    void restore_archivedFile_returns200() throws Exception {
        mockMvc.perform(put("/api/files/" + fileId + "/restore")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isOk());

        verify(fileService).restore(fileId, userId);
    }

    @Test
    void restore_notArchived_returns400() throws Exception {
        doThrow(new FileValidationException("File is not archived"))
            .when(fileService).restore(fileId, userId);

        mockMvc.perform(put("/api/files/" + fileId + "/restore")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("File is not archived"));
    }

    @Test
    void deleteByUser_returns200() throws Exception {
        mockMvc.perform(put("/api/files/" + fileId + "/delete")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isOk());

        verify(fileService).deleteByUser(fileId, userId);
    }

    @Test
    void deleteByUser_alreadyDeleted_returns400() throws Exception {
        doThrow(new FileValidationException("File is already deleted"))
            .when(fileService).deleteByUser(fileId, userId);

        mockMvc.perform(put("/api/files/" + fileId + "/delete")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("File is already deleted"));
    }

    @Test
    void deleteByAdmin_returns204() throws Exception {
        mockMvc.perform(delete("/api/files/" + fileId + "/admin")
                .header("X-User-Role", "ADMIN"))
            .andExpect(status().isNoContent());

        verify(fileService).deleteByAdmin(fileId, "ADMIN");
    }

    @Test
    void deleteByAdmin_fileNotFound_returns404() throws Exception {
        doThrow(new FileNotFoundException("File not found: " + fileId))
            .when(fileService).deleteByAdmin(fileId, "ADMIN");

        mockMvc.perform(delete("/api/files/" + fileId + "/admin")
                .header("X-User-Role", "ADMIN"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("File not found"));
    }

    @Test
    void delete_archivedFile_returns204() throws Exception {
        mockMvc.perform(delete("/api/files/" + fileId)
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isNoContent());

        verify(fileService).delete(fileId, userId);
    }

    @Test
    void delete_activeFile_returns400() throws Exception {
        doThrow(new FileValidationException("Cannot delete an active file. Archive it first."))
            .when(fileService).delete(fileId, userId);

        mockMvc.perform(delete("/api/files/" + fileId)
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Cannot delete an active file. Archive it first."));
    }

    @Test
    void unexpectedException_returns500() throws Exception {
        doThrow(new RuntimeException("Unexpected error"))
            .when(fileService).download(fileId, userId);

        mockMvc.perform(get("/api/files/" + fileId + "/content")
                .header("X-User-Id", userId.toString()))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.error").value("Internal server error"));
    }
}
