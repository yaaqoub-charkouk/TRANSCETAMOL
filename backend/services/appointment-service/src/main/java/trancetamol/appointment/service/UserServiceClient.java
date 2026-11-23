
package trancetamol.appointment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import trancetamol.appointment.dto.response.DoctorSecretaryResponse;

import java.util.List;
import java.util.UUID;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(
            RestClient.Builder builder,
            @Value("${services.user.url}") String userServiceUrl
    ) {
        this.restClient = builder
                .baseUrl(userServiceUrl)
                .build();
    }

    public boolean isSecretaryAssignedToDoctor(
            UUID secretaryId,
            UUID doctorId,
            String accessToken
    ) {
        try {
            List<DoctorSecretaryResponse> doctors =
                    restClient.get()
                            .uri(
                                    "/api/user/secretaries/{id}/doctors",
                                    secretaryId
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
}
