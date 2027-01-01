package com.transcetamol.fileservice.service;

import com.transcetamol.fileservice.client.PatientRelationshipClient;
import com.transcetamol.fileservice.exception.FileNotFoundException;
import com.transcetamol.fileservice.models.FileStatus;
import com.transcetamol.fileservice.repository.FileMetadataRepository;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class FileReadAccessService {
    private final FileMetadataRepository files;
    private final PatientRelationshipClient relationships;

    public FileReadAccessService(FileMetadataRepository files, PatientRelationshipClient relationships) {
        this.files = files;
        this.relationships = relationships;
    }

    public UUID authorizedOwner(UUID fileId, JwtAuthenticationToken authentication) {
        if (authentication == null || !authentication.isAuthenticated()) throw notFound();
        UUID caller = UUID.fromString(authentication.getToken().getSubject());
        var file = files.findById(fileId).orElseThrow(this::notFound);
        if (caller.equals(file.getUploadedBy())) return caller;
        if (file.getCategory() == com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF) throw notFound();
        boolean doctor = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_DOCTOR".equals(authority.getAuthority()));
        if (!doctor || file.getStatus() != FileStatus.ACTIVE) throw notFound();
        if (!relationships.isActive(caller, file.getUploadedBy())) throw notFound();
        return file.getUploadedBy();
    }

    private FileNotFoundException notFound() {
        return new FileNotFoundException("File not found or you don't have permission to access it");
    }

    public UUID adminProfilePicture(UUID userId) {
        return activeProfilePicture(userId, relationships.profilePicture(userId));
    }

    public UUID publicDoctorProfilePicture(UUID doctorId) {
        return activeProfilePicture(doctorId, relationships.doctorProfilePicture(doctorId));
    }

    private UUID activeProfilePicture(UUID userId, UUID id) {
        if (id == null) throw notFound();
        var file = files.findById(id).orElseThrow(this::notFound);
        if (!userId.equals(file.getUploadedBy()) || file.getStatus() != FileStatus.ACTIVE
                || !java.util.List.of("image/jpeg", "image/png", "image/webp", "image/gif").contains(file.getMimeType())
                || file.getCategory() == com.transcetamol.fileservice.models.FileCategory.FAMILY_PROOF) throw notFound();
        return id;
    }
}
