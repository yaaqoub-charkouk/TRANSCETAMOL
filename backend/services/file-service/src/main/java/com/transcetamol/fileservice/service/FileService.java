package com.transcetamol.fileservice.service;

import com.transcetamol.fileservice.dto.FileMetadataResponse;
import com.transcetamol.fileservice.dto.FileUploadResponse;
import com.transcetamol.fileservice.entity.FileMetadata;
import com.transcetamol.fileservice.exception.FileNotFoundException;
import com.transcetamol.fileservice.exception.FileValidationException;
import com.transcetamol.fileservice.repository.FileMetadataRepository;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FileService {

    private final FileMetadataRepository fileMetadataRepository;
    private final Path storageLocation;

    @Value("${app.file.max-size}")
    private long maxSize;

    @Value("${app.file.allowed-types}")
    private List<String> allowedTypes;

    public FileService(FileMetadataRepository fileMetadataRepository,
                       @Value("${app.file.storage-path}") String storagePath) {
        this.fileMetadataRepository = fileMetadataRepository;
        this.storageLocation = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageLocation);
        } catch (IOException e) {
            throw new FileValidationException("Could not create storage directory", e);
        }
    }

    @Transactional
    public FileUploadResponse upload(MultipartFile file, UUID ownerId) {
        validateFile(file);

        String storedName = UUID.randomUUID().toString();
        String extension = getExtension(file.getOriginalFilename());
        String fullName = storedName + extension;
        Path destination = storageLocation.resolve(fullName).normalize();

        try {
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileValidationException("Failed to store file", e);
        }

        FileMetadata metadata = new FileMetadata(
            file.getOriginalFilename(),
            fullName,
            file.getContentType(),
            file.getSize(),
            ownerId,
            destination.toString()
        );

        FileMetadata saved = fileMetadataRepository.save(metadata);

        return new FileUploadResponse(
            saved.getId(),
            saved.getOriginalName(),
            saved.getContentType(),
            saved.getSize(),
            saved.getCreatedAt(),
            "/files/" + saved.getId()
        );
    }

    public Resource download(UUID fileId, UUID ownerId) {
        FileMetadata metadata = findFileOrThrow(fileId, ownerId);

        Path filePath = Paths.get(metadata.getStoragePath()).normalize();
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            }
            throw new FileNotFoundException("File not found on disk: " + metadata.getOriginalName());
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("File not found: " + metadata.getOriginalName(), e);
        }
    }

    public FileMetadataResponse getMetadata(UUID fileId, UUID ownerId) {
        FileMetadata metadata = findFileOrThrow(fileId, ownerId);

        return new FileMetadataResponse(
            metadata.getId(),
            metadata.getOriginalName(),
            metadata.getContentType(),
            metadata.getSize(),
            metadata.getOwnerId(),
            metadata.getCreatedAt(),
            "/files/" + metadata.getId()
        );
    }

    public List<FileMetadataResponse> listFiles(UUID ownerId) {
        return fileMetadataRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId)
            .stream()
            .map(m -> new FileMetadataResponse(
                m.getId(),
                m.getOriginalName(),
                m.getContentType(),
                m.getSize(),
                m.getOwnerId(),
                m.getCreatedAt(),
                "/files/" + m.getId()
            ))
            .collect(Collectors.toList());
    }

    @Transactional
    public void delete(UUID fileId, UUID ownerId) {
        FileMetadata metadata = findFileOrThrow(fileId, ownerId);

        Path filePath = Paths.get(metadata.getStoragePath()).normalize();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log but don't fail — DB cleanup is more important
        }

        fileMetadataRepository.delete(metadata);
    }

    private FileMetadata findFileOrThrow(UUID fileId, UUID ownerId) {
        return fileMetadataRepository.findByIdAndOwnerId(fileId, ownerId)
            .orElseThrow(() -> new FileNotFoundException(
                "File not found or you don't have permission to access it"));
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileValidationException("File is empty");
        }

        if (file.getSize() > maxSize) {
            throw new FileValidationException(
                "File size exceeds maximum allowed size of " + (maxSize / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new FileValidationException(
                "File type not allowed. Allowed types: " + String.join(", ", allowedTypes));
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
