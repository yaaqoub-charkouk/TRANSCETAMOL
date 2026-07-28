package com.transcetamol.fileservice.service;

import com.transcetamol.fileservice.config.FileStorageProperties;
import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.entity.FileCategory;
import com.transcetamol.fileservice.entity.FileMetadata;
import com.transcetamol.fileservice.entity.FileStatus;
import com.transcetamol.fileservice.exception.FileNotFoundException;
import com.transcetamol.fileservice.exception.FileValidationException;
import com.transcetamol.fileservice.repository.FileMetadataRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FileService {

    private final FileMetadataRepository fileMetadataRepository;
    private final Path storageLocation;
    private final FileStorageProperties fileStorageProperties;

    public FileService(FileMetadataRepository fileMetadataRepository,
                       FileStorageProperties fileStorageProperties) {
        this.fileMetadataRepository = fileMetadataRepository;
        this.fileStorageProperties = fileStorageProperties;
        this.storageLocation = Paths.get(fileStorageProperties.getStoragePath()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageLocation);
        } catch (IOException e) {
            throw new FileValidationException("Could not create storage directory", e);
        }
    }

    @Transactional
    public FileUploadResponse upload(MultipartFile file, UUID uploadedBy, FileCategory category, Integer version) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String storedFilename = UUID.randomUUID().toString() + extension;

        Path yearMonthDir = storageLocation.resolve(
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM"))
        );
        try {
            Files.createDirectories(yearMonthDir);
        } catch (IOException e) {
            throw new FileValidationException("Could not create storage directory", e);
        }

        Path destination = yearMonthDir.resolve(storedFilename).normalize();

        try {
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileValidationException("Failed to store file", e);
        }

        String checksum = computeChecksum(destination);

        FileMetadata metadata = new FileMetadata(
            category,
            version != null ? version : 1,
            storedFilename,
            originalFilename,
            file.getContentType(),
            extension,
            file.getSize(),
            destination.toString(),
            checksum,
            FileStatus.ACTIVE,
            uploadedBy
        );

        FileMetadata saved = fileMetadataRepository.save(metadata);

        return new FileUploadResponse(
            saved.getId(),
            saved.getCategory(),
            saved.getVersion(),
            saved.getOriginalFilename(),
            saved.getMimeType(),
            saved.getExtension(),
            saved.getSize(),
            saved.getChecksum(),
            saved.getUploadedAt(),
            "/files/" + saved.getId() + "/metadata"
        );
    }

    public Resource download(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        Path filePath = Paths.get(metadata.getStoragePath()).normalize();
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            }
            throw new FileNotFoundException("File not found on disk: " + metadata.getOriginalFilename());
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("File not found: " + metadata.getOriginalFilename(), e);
        }
    }

    public FileMetadataResponse getMetadata(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        return new FileMetadataResponse(
            metadata.getId(),
            metadata.getCategory(),
            metadata.getVersion(),
            metadata.getOriginalFilename(),
            metadata.getMimeType(),
            metadata.getExtension(),
            metadata.getSize(),
            metadata.getChecksum(),
            metadata.getStatus(),
            metadata.getUploadedBy(),
            metadata.getUploadedAt(),
            metadata.getArchivedAt(),
            metadata.getRestoredAt(),
            metadata.getDeletedAt(),
            "/files/" + metadata.getId() + "/content"
        );
    }

    @Transactional
    public void archive(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        if (metadata.getStatus() == FileStatus.ARCHIVED) {
            throw new FileValidationException("File is already archived");
        }

        metadata.setStatus(FileStatus.ARCHIVED);
        metadata.setArchivedAt(LocalDateTime.now());
        fileMetadataRepository.save(metadata);
    }

    @Transactional
    public void restore(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        if (metadata.getStatus() == FileStatus.ACTIVE) {
            throw new FileValidationException("File is not archived");
        }

        metadata.setStatus(FileStatus.ACTIVE);
        metadata.setRestoredAt(LocalDateTime.now());
        metadata.setArchivedAt(null);
        fileMetadataRepository.save(metadata);
    }

    @Transactional
    public void delete(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        if (metadata.getStatus() == FileStatus.ACTIVE) {
            throw new FileValidationException("Cannot delete an active file. Archive it first.");
        }

        Path filePath = Paths.get(metadata.getStoragePath()).normalize();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
        }

        fileMetadataRepository.delete(metadata);
    }

    @Transactional
    public void deleteByUser(UUID fileId, UUID uploadedBy) {
        FileMetadata metadata = findFileOrThrow(fileId, uploadedBy);

        if (metadata.getStatus() == FileStatus.DELETED) {
            throw new FileValidationException("File is already deleted");
        }

        metadata.setStatus(FileStatus.DELETED);
        metadata.setDeletedAt(LocalDateTime.now());
        fileMetadataRepository.save(metadata);
    }

    // add here the authorization for ADMIN made by adnino
    @Transactional
    public void deleteByAdmin(UUID fileId, String userRole) {

        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));

        Path filePath = Paths.get(metadata.getStoragePath()).normalize();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
        }

        fileMetadataRepository.delete(metadata);
    }

    private FileMetadata findFileOrThrow(UUID fileId, UUID uploadedBy) {
        return fileMetadataRepository.findByIdAndUploadedBy(fileId, uploadedBy)
            .orElseThrow(() -> new FileNotFoundException(
                "File not found or you don't have permission to access it"));
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileValidationException("File is empty");
        }

        if (file.getSize() > fileStorageProperties.getMaxSize()) {
            throw new FileValidationException(
                "File size exceeds maximum allowed size of " + (fileStorageProperties.getMaxSize() / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !fileStorageProperties.getAllowedTypes().contains(contentType)) {
            throw new FileValidationException(
                "File type not allowed. Allowed types: " + String.join(", ", fileStorageProperties.getAllowedTypes()));
        }
    }

    private String computeChecksum(Path filePath) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(filePath);
            byte[] hash = digest.digest(fileBytes);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new FileValidationException("Failed to compute file checksum", e);
        }
    }

    private String computeChecksum(Path filePath) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(filePath);
            byte[] hash = digest.digest(fileBytes);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new FileValidationException("Failed to compute file checksum", e);
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
