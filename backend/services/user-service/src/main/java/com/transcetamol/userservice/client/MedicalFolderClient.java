package com.transcetamol.userservice.client;

import com.transcetamol.userservice.models.enums.BloodType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.UUID;

@Component
public class MedicalFolderClient {
    private final RestClient http;
    private final String baseUrl;

    public MedicalFolderClient(
            @Value("${medical-folder.base-url:http://localhost:8086}") String baseUrl) {
        this.baseUrl = baseUrl;
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    public UUID create(UUID userId) {
        var response = http.post().uri(baseUrl + "/internal/medical-folders/{id}", userId)
                .retrieve().body(Folder.class);
        if (response == null || response.medicalFolderId() == null || !userId.equals(response.patientId())) {
            throw new IllegalStateException("Medical folder response does not match the requested user");
        }
        return response.medicalFolderId();
    }

    private record Folder(UUID medicalFolderId, UUID patientId) {}

    public void updateBloodGroup(UUID userId, BloodType bloodType) {
        http.put().uri(baseUrl + "/internal/medical-folders/{id}/blood-group", userId)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(new UpdateBloodGroupRequest(java.util.Objects.requireNonNull(bloodType)))
                .retrieve().toBodilessEntity();
    }

    private record UpdateBloodGroupRequest(BloodType bloodType) {}
}
