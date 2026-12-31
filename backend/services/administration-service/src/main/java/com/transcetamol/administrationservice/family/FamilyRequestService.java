package com.transcetamol.administrationservice.family;

import com.transcetamol.administrationservice.client.FamilyBackendClient;
import com.transcetamol.administrationservice.family.FamilyDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class FamilyRequestService {
    private final FamilyRequestRepository requests;
    private final FamilyBackendClient backend;
    private final FamilyDecisionStore decisions;

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Summary summary() {
        var recent = withNames(requests.findTop5ByOrderBySubmittedAtDescIdAsc()).stream()
                .map(r -> new RecentRequest(r.getId(), r.getType(), r.getStatus(), r.getSubmittedAt(),
                        name(r.getParentFirstName(), r.getParentLastName()), name(r.getFirstName(), r.getLastName()), r.getParentId(), r.getChildId()))
                .toList();
        return new Summary(requests.countByStatus(Status.PENDING), recent);
    }

    public List<FamilyRequest> list(Status status) {
        return withNames(requests.findByStatusOrderBySubmittedAtAsc(status));
    }

    public ActivityPage activity(int page) {
        var result = requests.findByDecidedAtIsNotNullOrderByDecidedAtDescIdDesc(
                org.springframework.data.domain.PageRequest.of(Math.max(page, 0), 20));
        withNames(result.getContent());
        var items = result.map(r -> new Activity(r.getId(), r.getDecidedAt(), r.getReviewerName(),
                name(r.getParentFirstName(), r.getParentLastName()) + " · " + name(r.getFirstName(), r.getLastName()),
                r.getDecision() == null ? "REJECT" : r.getDecision().name(), r.getRejectionReason(), r.getStatus(), r.getAdminId(), r.getParentId(), r.getChildId()));
        return new ActivityPage(items.getContent(), result.isLast());
    }

    private List<FamilyRequest> withNames(List<FamilyRequest> rows) {
        var ids = new HashSet<UUID>();
        for (var row : rows) {
            if (row.getType() == Type.REMOVE_LINK && row.getChildId() != null) ids.add(row.getChildId());
            if (row.getAdminId() != null) ids.add(row.getAdminId());
        }
        Map<UUID, UserSummary> users;
        try {
            users = backend.summaries(ids);
        } catch (org.springframework.web.client.RestClientException unavailable) {
            return rows;
        }
        for (var row : rows) {
            var reviewer = row.getAdminId() == null ? null : users.get(row.getAdminId());
            if (reviewer != null) row.setReviewerName(name(reviewer.firstName(), reviewer.lastName()));
            var child = row.getChildId() == null ? null : users.get(row.getChildId());
            if (row.getType() == Type.REMOVE_LINK && child != null) {
                row.setFirstName(child.firstName());
                row.setLastName(child.lastName());
            }
        }
        return rows;
    }

    private String name(String first, String last) {
        var value = (Objects.toString(first, "") + " " + Objects.toString(last, "")).trim();
        return value.isEmpty() ? "Name unavailable" : value;
    }

    public Created submit(UUID parentId, Submit input) {
        if (input.type() == Type.ADD_CHILD) {
            if (blank(input.firstName()) || blank(input.lastName()) || input.dateOfBirth() == null
                    || input.relationship() == null || input.proofFileId() == null || input.childId() != null) {
                throw new ResponseStatusException(BAD_REQUEST, "ADD_CHILD requires name, birth date, relationship and proofFileId");
            }
            backend.verifyProof(input.proofFileId(), parentId);
        } else {
            if (input.childId() == null || blank(input.reason())) throw new ResponseStatusException(BAD_REQUEST, "REMOVE_LINK requires childId and reason");
            if (!backend.link(parentId, input.childId()).approved()) throw new ResponseStatusException(CONFLICT, "No approved link to remove");
        }
        var parent = backend.parent(parentId);
        if (parent == null) throw new ResponseStatusException(BAD_GATEWAY, "Parent details unavailable");
        var request = new FamilyRequest();
        request.setId(UUID.randomUUID()); request.setParentId(parentId);
        request.setParentFirstName(parent.firstName()); request.setParentLastName(parent.lastName());
        request.setType(input.type()); request.setStatus(Status.PENDING); request.setSubmittedAt(Instant.now());
        if (input.type() == Type.ADD_CHILD) {
            request.setFirstName(input.firstName().trim()); request.setLastName(input.lastName().trim());
            request.setDateOfBirth(input.dateOfBirth()); request.setRelationship(input.relationship());
            request.setProofFileId(input.proofFileId());
        } else { request.setChildId(input.childId()); request.setReason(input.reason().trim()); }
        requests.save(request);
        return new Created(request.getId(), request.getStatus());
    }

    public FamilyRequest get(UUID id) {
        return requests.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Request not found"));
    }

    public Detail detail(UUID id) {
        var request = get(id);
        withNames(List.of(request));
        if (request.getProofFileId() != null) {
            try {
                request.setProofFileName(backend.proofName(request.getProofFileId(), request.getParentId()));
            } catch (org.springframework.web.client.RestClientException unavailable) {
                // An archived proof must not prevent reading the decision.
            }
        }
        Link link = request.getType() == Type.REMOVE_LINK ? backend.link(request.getParentId(), request.getChildId()) : null;
        return new Detail(request, link, link != null && link.approved() && !link.anotherResponsibleRemains());
    }

    public List<Candidate> candidates(UUID id) {
        var request = get(id);
        if (request.getType() != Type.ADD_CHILD) throw new ResponseStatusException(BAD_REQUEST, "Candidates apply to ADD_CHILD only");
        return backend.candidates(request.getFirstName(), request.getLastName(), request.getDateOfBirth());
    }

    public FamilyRequest approve(UUID id, UUID adminId, Decision decision) {
        var current = get(id);
        if (current.getStatus() == Status.PENDING) {
            if (decision.action() == Action.LINK && candidates(id).stream().noneMatch(c -> c.childId().equals(decision.childId()))) {
                throw new ResponseStatusException(BAD_REQUEST, "Choose a matching candidate");
            }
            if (current.getType() == Type.REMOVE_LINK) {
                var link = backend.link(current.getParentId(), current.getChildId());
                if (!link.approved()) throw new ResponseStatusException(CONFLICT, "Link no longer exists");
                if (!link.anotherResponsibleRemains() && !decision.confirmLastResponsible()) {
                    throw new ResponseStatusException(CONFLICT, "Last responsible: explicit confirmation is required");
                }
            }
        }
        // This separate transactional bean commits APPROVING before the network call.
        var request = decisions.prepare(id, adminId, decision);
        if (request.getStatus() == Status.APPROVED) return request;
        var approval = new Approval(request.getDecision(), request.getParentId(),
                request.getDecision() == Action.CREATE ? null : request.getChildId(),
                request.getFirstName(), request.getLastName(), request.getDateOfBirth(), request.getRelationship(), request.isConfirmLastResponsible());
        var applied = backend.apply(id, approval);
        if (applied == null || applied.childId() == null) throw new ResponseStatusException(BAD_GATEWAY, "Approval not confirmed; retry the same request");
        return decisions.complete(id, applied.childId());
    }

    public void proof(UUID id, jakarta.servlet.http.HttpServletResponse response) {
        var request = get(id);
        if (request.getProofFileId() == null) throw new ResponseStatusException(NOT_FOUND, "No proof on this request");
        backend.streamProof(request.getProofFileId(), request.getParentId(), response);
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
