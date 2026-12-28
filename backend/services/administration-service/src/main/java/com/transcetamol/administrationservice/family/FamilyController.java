package com.transcetamol.administrationservice.family;
import com.transcetamol.administrationservice.family.FamilyDtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/administration/family")
@RequiredArgsConstructor
public class FamilyController {
    private final FamilyRequestService service;
    private final FamilyDecisionStore decisions;
    private final FamilyRequestRepository requests;
    @PostMapping("/me/requests") @ResponseStatus(HttpStatus.CREATED)
    public Created submit(@AuthenticationPrincipal(expression="T(java.util.UUID).fromString(subject)") UUID parentId,
                          @Valid @RequestBody Submit body) { return service.submit(parentId, body); }
    @GetMapping("/me/requests")
    public List<FamilyRequest> mine(@AuthenticationPrincipal(expression="T(java.util.UUID).fromString(subject)") UUID parentId) {
        return requests.findByParentIdOrderBySubmittedAtDesc(parentId);
    }
    @GetMapping("/admin/summary")
    public Summary summary() {
        return service.summary();
    }

    @GetMapping("/admin/requests")
    public List<FamilyRequest> list(@RequestParam(defaultValue="PENDING") Status status) {
        return service.list(status);
    }
    @GetMapping("/admin/activity")
    public ActivityPage activity(@RequestParam(defaultValue="0") int page) {
        return service.activity(page);
    }
    @GetMapping("/admin/requests/{id}") public Detail detail(@PathVariable UUID id) { return service.detail(id); }
    @GetMapping("/admin/requests/{id}/candidates") public List<Candidate> candidates(@PathVariable UUID id) { return service.candidates(id); }
    @GetMapping("/admin/requests/{id}/proof") public void proof(@PathVariable UUID id, jakarta.servlet.http.HttpServletResponse response) { service.proof(id, response); }
    @PostMapping("/admin/requests/{id}/approve")
    public FamilyRequest approve(@PathVariable UUID id, @Valid @RequestBody Decision body,
            @AuthenticationPrincipal(expression="T(java.util.UUID).fromString(subject)") UUID adminId) {
        return service.approve(id, adminId, body);
    }
    @PostMapping("/admin/requests/{id}/reject")
    public FamilyRequest reject(@PathVariable UUID id, @Valid @RequestBody Reject body,
            @AuthenticationPrincipal(expression="T(java.util.UUID).fromString(subject)") UUID adminId) {
        return decisions.reject(id, adminId, body);
    }
}
