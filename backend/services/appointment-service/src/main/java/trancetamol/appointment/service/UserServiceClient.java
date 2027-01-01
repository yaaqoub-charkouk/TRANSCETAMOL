
package trancetamol.appointment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.dto.response.DoctorSecretaryResponse;
import org.springframework.web.client.RestClientResponseException;
import trancetamol.appointment.dto.request.CareAppointmentAccessRequest;

import java.util.List;
import java.util.UUID;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(
            @Value("${services.user.url}") String userServiceUrl
    ) {
        this.restClient = ServiceHttpClientFactory.create(userServiceUrl);
    }

    public boolean isSecretaryAssignedToDoctor(
//            UUID secretaryId,
            UUID doctorId,
            String accessToken
    ) {
        try {
            List<DoctorSecretaryResponse> doctors =
                    restClient.get()
                            .uri(
                                    "/api/user/secretaries/me/doctors"
                            )
                            .headers(headers ->
                                    headers.setBearerAuth(accessToken)
                            )
                            .retrieve()
                            .body(
                                    new ParameterizedTypeReference<
                                            List<DoctorSecretaryResponse>>() {}
                            );

            if (doctors == null) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid response from User Service"
                );
            }

            for (DoctorSecretaryResponse doctor : doctors) {
                if (doctorId.equals(doctor.doctorId())) {
                    return true;
                }
            }

            return false;

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to check doctor-secretary relationship",
                    e
            );
        }
    }

    public void requireApprovedParentChild(
            UUID parentId,
            UUID childId,
            String accessToken
    ) {
        if (parentId == null || childId == null) {
            throw new IllegalArgumentException(
                    "Parent ID and child ID are required"
            );
        }

        final Boolean approved;

        try {
            approved = restClient.get()
                    .uri(
                            "/internal/family/parents/{parentId}/children/{childId}/approved",
                            parentId,
                            childId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(accessToken)
                    )
                    .retrieve()
                    .body(Boolean.class);

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify parent-child relationship",
                    e
            );
        }

        if (approved == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Invalid family verification response"
            );
        }

        if (!approved) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not an approved parent of this child"
            );
        }
    }


    public void updateCareAccess(
            UUID appointmentId,
            CareAppointmentAccessRequest request,
            String serviceAccessToken
    ) {
        if (appointmentId == null || request == null
                || serviceAccessToken == null
                || serviceAccessToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Appointment ID, request and service token are required"
            );
        }

        try {
            var response = restClient.put()
                    .uri(
                            "/internal/care/appointments/{appointmentId}",
                            appointmentId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(serviceAccessToken)
                    )
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            if (response.getStatusCode().value() != 204) {
                throw new IllegalStateException(
                        "User Service did not acknowledge care-access update"
                );
            }

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "User Service rejected care-access update with HTTP "
                            + e.getStatusCode().value(),
                    e
            );

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "Unable to synchronize care access with User Service",
                    e
            );
        }
    }

    public record ActiveSecretariesResponse(
            List<UUID> secretaryIds
    ) {}

    public List<UUID> getActiveSecretaryIds(
            UUID doctorId,
            String serviceAccessToken
    ) {
        if (doctorId == null
                || serviceAccessToken == null
                || serviceAccessToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Doctor ID and service token are required"
            );
        }

        try {
            var response = restClient.get()
                    .uri(
                            "/internal/doctors/{doctorId}/secretaries/active",
                            doctorId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(serviceAccessToken)
                    )
                    .retrieve()
                    .toEntity(ActiveSecretariesResponse.class);

            ActiveSecretariesResponse body = response.getBody();

            if (response.getStatusCode().value() != 200
                    || body == null
                    || body.secretaryIds() == null
                    || body.secretaryIds().stream().anyMatch(id -> id == null)) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid active-secretaries response"
                );
            }

            return body.secretaryIds().stream()
                    .distinct()
                    .toList();

        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to retrieve active secretaries",
                    ex
            );
        }
    }

}
