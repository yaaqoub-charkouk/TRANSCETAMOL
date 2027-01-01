package com.transcetamol.fileservice.client;

import com.transcetamol.fileservice.exception.RelationshipUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.util.UUID;

@Component
public class PatientRelationshipClient {
    private final RestClient client;

    public PatientRelationshipClient(
            @Value("${app.file.relationship.user-service-uri}") String uri,
            @Value("${app.file.relationship.service-token:}") String token) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        var builder = RestClient.builder().baseUrl(uri).requestFactory(factory);
        if (!token.isBlank()) builder.defaultHeader("Authorization", "Bearer " + token);
        client = builder.build();
    }

    public boolean isActive(UUID doctorId, UUID patientId) {
        try {
            Boolean active = client.get()
                    .uri("/internal/doctors/{doctorId}/patients/{patientId}/active", doctorId, patientId)
                    .retrieve().body(Boolean.class);
            if (active == null) throw new RelationshipUnavailableException();
            return active;
        } catch (RestClientException ex) {
            throw new RelationshipUnavailableException();
        }
    }

    public UUID profilePicture(UUID userId) {
        try {
            var profile = client.get().uri("/internal/users/{id}/summary", userId)
                    .retrieve().body(ProfilePicture.class);
            return profile == null ? null : profile.profilePictureId();
        } catch (RestClientException ex) {
            throw new RelationshipUnavailableException();
        }
    }

    public UUID doctorProfilePicture(UUID doctorId) {
        try {
            var profile = client.get().uri("/api/user/doctors/{id}/public", doctorId)
                    .retrieve().body(ProfilePicture.class);
            return profile == null ? null : profile.profilePictureId();
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound ex) {
            throw new com.transcetamol.fileservice.exception.FileNotFoundException("Doctor photo not found");
        } catch (RestClientException ex) {
            throw new RelationshipUnavailableException();
        }
    }

    private record ProfilePicture(UUID profilePictureId) {}
}
