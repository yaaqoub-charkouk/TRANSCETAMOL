package com.transcetamol.userservice.dto;

import com.transcetamol.userservice.models.enums.ResponsibleRelationship;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public final class FamilyDtos {
    private FamilyDtos() {}
    public enum Action { CREATE, LINK, REVOKE }
    public record Approval(@NotNull Action action, @NotNull UUID parentId, UUID childId,
            @Size(max = 100) String firstName, @Size(max = 100) String lastName,
            @Past LocalDate dateOfBirth, ResponsibleRelationship relationship, boolean confirmLastResponsible) {}
    public record Result(UUID childId) {}
    public record Candidate(UUID childId, String firstName, String lastName, LocalDate dateOfBirth) {}
    public record Link(boolean approved, boolean anotherResponsibleRemains) {}
}
