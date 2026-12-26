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
        var recent = requests.findTop5ByOrderBySubmittedAtDescIdAsc().stream()
                .map(r -> new RecentRequest(r.getId(), r.getType(), r.getStatus(), r.getSubmittedAt()))
                .toList();
        return new Summary(requests.countByStatus(Status.PENDING), recent);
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
