package com.transcetamol.doctorverificationservice.client;

import com.transcetamol.doctorverificationservice.dto.external.FileMetadataSnapshot;
import com.transcetamol.doctorverificationservice.exception.DependencyUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Slf4j
@Component
public class FileServiceClient {

    private final RestClient restClient;

    public FileServiceClient(@Qualifier("fileServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Fetch file metadata as seen by the owner. Returns null when the file does not
     * exist or is not owned by the given user (File Service returns 404).
     */
    public FileMetadataSnapshot getFileMetadata(UUID fileId, UUID ownerUserId) {
        try {
            return restClient.get()
                    .uri("/api/files/{id}/metadata", fileId)
                    .header("X-User-Id", ownerUserId.toString())
                    .retrieve()
                    .body(FileMetadataSnapshot.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404) {
                return null;
            }
            throw new DependencyUnavailableException("File Service rejected the metadata request", e);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("File Service unavailable while fetching file metadata", e);
        }
    }
}
