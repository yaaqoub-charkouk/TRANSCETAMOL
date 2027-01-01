package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.repository.DoctorProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/user/doctors")
public class DoctorPhotoController {
    private final DoctorProfileRepository doctors;
    private final RestClient files;

    public DoctorPhotoController(DoctorProfileRepository doctors,
            @Value("${USER_FILE_SERVICE_URL:http://localhost:8081}") String fileServiceUrl) {
        this.doctors = doctors;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.files = RestClient.builder().baseUrl(fileServiceUrl).requestFactory(factory).build();
    }

    @GetMapping("/{doctorId}/profile-picture")
    public ResponseEntity<byte[]> profilePicture(@PathVariable UUID doctorId) {
        if (!doctors.existsByUserId(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo not found");
        }
        try {
            var photo = files.get().uri("/internal/files/doctors/{id}/profile-picture", doctorId)
                    .retrieve().toEntity(byte[].class);
            return ResponseEntity.ok()
                    .contentType(photo.getHeaders().getContentType())
                    .header("Cache-Control", "no-store")
                    .body(photo.getBody());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo not found");
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Doctor photo unavailable");
        }
    }
}
