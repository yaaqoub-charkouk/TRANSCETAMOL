package com.transcetamol.administrationservice.client;

import com.transcetamol.administrationservice.config.FamilyIntegrationProperties;
import com.transcetamol.administrationservice.family.FamilyDtos.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.io.OutputStream;
import java.util.*;

@Component
public class FamilyBackendClient {
    private final FamilyIntegrationProperties config;
    private final RestClient http;
    public FamilyBackendClient(FamilyIntegrationProperties config) {
        this.config = config;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); factory.setReadTimeout(15000);
        http = RestClient.builder().requestFactory(factory).build();
    }

    private String token() {
        if (config.getClientSecret().isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Administration service credentials are not configured");
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials"); form.add("client_id", config.getClientId());
        form.add("client_secret", config.getClientSecret());
        var response = http.post().uri(config.getTokenUrl()).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(Token.class);
        if (response == null || response.access_token() == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Service token unavailable");
        return response.access_token();
    }

    public UserSummary parent(UUID id) {
        return http.get().uri(config.getUserUrl()+"/internal/users/{id}/summary", id)
                .headers(h -> h.setBearerAuth(token())).retrieve().body(UserSummary.class);
    }

    public Map<UUID, UserSummary> summaries(Set<UUID> ids) {
        if (ids.isEmpty()) return Map.of();
        var result = new HashMap<UUID, UserSummary>();
        var users = http.get().uri(config.getUserUrl()+"/internal/users/batch?ids={ids}",
                String.join(",", ids.stream().map(UUID::toString).toList()))
                .headers(h -> h.setBearerAuth(token())).retrieve().body(new ParameterizedTypeReference<List<UserSummary>>() {});
        if (users != null) users.forEach(user -> result.put(user.id(), user));
        return result;
    }

    public String proofName(UUID id, UUID ownerId) {
        var result = http.get().uri(config.getFileUrl()+"/internal/files/{id}/proof-name?ownerId={owner}", id, ownerId)
                .headers(h -> h.setBearerAuth(token())).retrieve().body(ProofName.class);
        return result == null ? null : result.fileName();
    }

    public Link link(UUID parentId, UUID childId) {
        return http.get().uri(config.getUserUrl()+"/internal/family/parents/{parentId}/children/{childId}/review", parentId, childId)
                .headers(h -> h.setBearerAuth(token())).retrieve().body(Link.class);
    }

    public List<Candidate> candidates(String first, String last, java.time.LocalDate dob) {
        return http.get().uri(org.springframework.web.util.UriComponentsBuilder.fromUriString(config.getUserUrl())
                .path("/internal/patients/family-candidates").queryParam("firstName", first)
                .queryParam("lastName", last).queryParam("dateOfBirth", dob).build().encode().toUri())
                .headers(h -> h.setBearerAuth(token())).retrieve().body(new ParameterizedTypeReference<List<Candidate>>() {});
    }

    public Applied apply(UUID requestId, Approval body) {
        return http.put().uri(config.getUserUrl()+"/internal/family/approvals/{id}", requestId)
                .headers(h -> h.setBearerAuth(token())).body(body).retrieve().body(Applied.class);
    }

    public void verifyProof(UUID id, UUID ownerId) {
        http.get().uri(config.getFileUrl()+"/internal/files/{id}/content?ownerId={owner}", id, ownerId)
                .headers(h -> h.setBearerAuth(token())).retrieve().toBodilessEntity();
    }

    public void streamProof(UUID id, UUID ownerId, jakarta.servlet.http.HttpServletResponse output) {
        http.get().uri(config.getFileUrl()+"/internal/files/{id}/content?ownerId={owner}", id, ownerId)
                .headers(h -> h.setBearerAuth(token())).exchange((request, response) -> {
                    if (!response.getStatusCode().is2xxSuccessful()) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Proof could not be loaded");
                    output.setContentType(Optional.ofNullable(response.getHeaders().getContentType()).orElse(MediaType.APPLICATION_OCTET_STREAM).toString());
                    output.setHeader("Content-Disposition", "attachment");
                    response.getBody().transferTo(output.getOutputStream());
                    return null;
                });
    }
    private record Token(String access_token) {}
}
