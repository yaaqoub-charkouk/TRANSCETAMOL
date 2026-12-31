package com.transcetamol.doctorverificationservice.client;

import com.transcetamol.doctorverificationservice.dto.external.DoctorProfileSnapshot;
import com.transcetamol.doctorverificationservice.dto.external.UserSummarySnapshot;
import com.transcetamol.doctorverificationservice.exception.DependencyUnavailableException;
import com.transcetamol.doctorverificationservice.exception.VerificationNotFoundException;
import com.transcetamol.doctorverificationservice.exception.VerificationRuleException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(@Qualifier("userServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public DoctorProfileSnapshot getDoctorProfile(UUID doctorUserId) {
        try {
            return restClient.get()
                    .uri("/internal/doctors/{id}", doctorUserId)
                    .retrieve()
                    .body(DoctorProfileSnapshot.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404) {
                throw new VerificationRuleException("Doctor profile not found in User Service for user " + doctorUserId);
            }
            throw new DependencyUnavailableException("User Service rejected the doctor-profile request", e);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("User Service unavailable while fetching doctor profile", e);
        }
    }

    public UserSummarySnapshot getUserSummary(UUID userId) {
        try {
            return restClient.get()
                    .uri("/internal/users/{id}/summary", userId)
                    .retrieve()
                    .body(UserSummarySnapshot.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404) {
                return null;
            }
            throw new DependencyUnavailableException("User Service rejected the user-summary request", e);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("User Service unavailable while fetching user summary", e);
        }
    }

    public java.util.Map<UUID, String> names(Collection<UUID> ids) {
        var result = new java.util.HashMap<UUID, String>();
        try {
            for (var user : getUserSummaries(ids)) result.put(user.getId(), user.fullName());
        } catch (DependencyUnavailableException unavailable) {
            // Keep the review and its history available when names cannot be loaded.
        }
        return result;
    }

    public List<UserSummarySnapshot> getUserSummaries(Collection<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        StringBuilder uri = new StringBuilder("/internal/users/batch?ids=");
        List<UUID> ids = userIds.stream().distinct().toList();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) uri.append(",");
            uri.append(ids.get(i));
        }
        try {
            return restClient.get()
                    .uri(uri.toString())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404 || e.getStatusCode().value() == 400) {
                return List.of();
            }
            throw new DependencyUnavailableException("User Service rejected the user-summary batch request", e);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("User Service unavailable while fetching user summaries", e);
        }
    }
}
