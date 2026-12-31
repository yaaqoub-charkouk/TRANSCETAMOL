package com.transcetamol.administrationservice.family;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.UUID;

public final class FamilyDtos {
    private FamilyDtos() {}

    public enum Type {
        ADD_CHILD, REMOVE_LINK
    }

    public enum Status {
        PENDING, APPROVING, APPROVED, REJECTED
    }

    public enum Action {
        CREATE, LINK, REVOKE
    }

    public enum Relationship {
        FATHER, MOTHER, GUARDIAN
    }

    public record Submit(@NotNull Type type, @Size(max=100) String firstName,
            @Size(max=100) String lastName, @Past LocalDate dateOfBirth, Relationship relationship,
            UUID proofFileId, UUID childId, @Size(max=2000) String reason) {}

    public record Decision(@NotNull Action action, UUID childId, boolean confirmLastResponsible) {}

    public record Reject(@NotBlank @Size(max=2000) String reason) {}

    public record Summary(long pendingRequestsCount, java.util.List<RecentRequest> recentRequests) {}

    public record RecentRequest(UUID requestId, Type type, Status status, Instant submittedAt,
                                String parentName, String childName, UUID parentId, UUID childId) {}

    public record Activity(UUID id, Instant at, String reviewer, String subject, String action,
                           String reason, Status status, UUID reviewerId, UUID parentId, UUID childId) {}
    public record ActivityPage(java.util.List<Activity> content, boolean last) {}

    public record ProofName(String fileName) {}

    public record Created(UUID requestId, Status status) {}

    public record Candidate(UUID childId, String firstName, String lastName, LocalDate dateOfBirth) {}

    public record Link(boolean approved, boolean anotherResponsibleRemains) {}

    public record UserSummary(UUID id, String firstName, String lastName) {}

    public record Applied(UUID childId) {}

    public record Approval(Action action, UUID parentId, UUID childId, String firstName,
            String lastName, LocalDate dateOfBirth, Relationship relationship, boolean confirmLastResponsible) {}

    public record Detail(FamilyRequest request, Link currentLink, boolean lastResponsibleReviewRequired) {}
}
