package com.transcetamol.fileservice.repository;

import com.transcetamol.fileservice.models.FileMetadata;
import com.transcetamol.fileservice.models.FileStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, UUID> {

    List<FileMetadata> findByUploadedByAndStatusOrderByUploadedAtDesc(UUID uploadedBy, FileStatus status);

    Optional<FileMetadata> findByIdAndUploadedBy(UUID id, UUID uploadedBy);

    boolean existsByIdAndUploadedBy(UUID id, UUID uploadedBy);
}
