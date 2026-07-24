package com.transcetamol.fileservice.repository;

import com.transcetamol.fileservice.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, UUID> {

    List<FileMetadata> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    Optional<FileMetadata> findByIdAndOwnerId(UUID id, UUID ownerId);
}
