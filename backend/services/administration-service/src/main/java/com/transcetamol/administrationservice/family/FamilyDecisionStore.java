package com.transcetamol.administrationservice.family;
import com.transcetamol.administrationservice.family.FamilyDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class FamilyDecisionStore {
    private final FamilyRequestRepository requests;
    @Transactional
    public FamilyRequest prepare(UUID id, UUID adminId, Decision decision) {
        var request = locked(id);
        if (request.getStatus() == Status.REJECTED) throw new ResponseStatusException(CONFLICT, "Request was rejected");

        if (request.getStatus() != Status.PENDING) {
            if (request.getDecision() != decision.action() || (decision.action() == Action.LINK && !Objects.equals(request.getChildId(), decision.childId()))) {
                throw new ResponseStatusException(CONFLICT, "Retry must use the original decision");
            }
            if (request.getStatus() == Status.APPROVING && decision.action() == Action.REVOKE && decision.confirmLastResponsible()) {
                request.setConfirmLastResponsible(true);
                requests.save(request);
            }
            return request;
        }

        if ((request.getType() == Type.REMOVE_LINK) != (decision.action() == Action.REVOKE)
                || (decision.action() == Action.LINK && decision.childId() == null)
                || (decision.action() != Action.LINK && decision.childId() != null)) {
            throw new ResponseStatusException(BAD_REQUEST, "Decision does not match request type");
        }
        if (decision.action() == Action.LINK) request.setChildId(decision.childId());
        request.setConfirmLastResponsible(decision.confirmLastResponsible());
        request.setDecision(decision.action()); request.setAdminId(adminId); request.setDecidedAt(Instant.now());
        request.setStatus(Status.APPROVING);
        return requests.save(request);
    }

    @Transactional
    public FamilyRequest complete(UUID id, UUID childId) {
        var request = locked(id);
        if (request.getStatus() != Status.APPROVING && request.getStatus() != Status.APPROVED) throw new ResponseStatusException(CONFLICT, "Request is not being approved");
        if (request.getChildId() != null && !request.getChildId().equals(childId)) throw new ResponseStatusException(BAD_GATEWAY, "Unexpected child ID from User Service");
        request.setChildId(childId); request.setStatus(Status.APPROVED);
        return requests.save(request);
    }

    @Transactional
    public FamilyRequest reject(UUID id, UUID adminId, Reject decision) {
        var request = locked(id);
        if (request.getStatus() != Status.PENDING) throw new ResponseStatusException(CONFLICT, "Only pending requests can be rejected");
        request.setAdminId(adminId); request.setDecidedAt(Instant.now()); request.setStatus(Status.REJECTED);
        request.setRejectionReason(decision.reason().trim());
        return requests.save(request);
    }

    private FamilyRequest locked(UUID id) {
        return requests.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Request not found"));
    }
}
