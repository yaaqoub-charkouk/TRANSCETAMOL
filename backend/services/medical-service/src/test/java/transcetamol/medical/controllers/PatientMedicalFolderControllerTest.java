package transcetamol.medical.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalFolderService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class PatientMedicalFolderControllerTest {
    private final UUID caller = UUID.randomUUID();
    private final UUID child = UUID.randomUUID();
    private final String baseUrl = "http://user-service";
    private final String approvalUrl = baseUrl + "/internal/family/parents/" + caller + "/children/" + child + "/approved";
    private final RestClient.Builder builder = RestClient.builder().baseUrl(baseUrl);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final UserServiceClient users = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(builder.build())).build().createClient(UserServiceClient.class);
    private final MedicalFolderService folders = mock(MedicalFolderService.class);
    private final PatientMedicalFolderController controller = new PatientMedicalFolderController(
            folders,
            new ConsultationAuthorizationService(users),
            new JwtRoleExtractor()
    );

    private Jwt token(String role) {
        return Jwt.withTokenValue("test")
                .header(
                        "alg",
                        "RS256"
                )
                .subject(caller.toString())
                .claim(
                        "realm_access",
                        Map.of(
                                "roles",
                                List.of(role)
                        )
                )
                .build();
    }

    @Test
    void assignmentUsesAuthenticatedDoctorEndpoint() {
        server.expect(requestTo(baseUrl + "/api/user/doctors/me/patients/" + child))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer doctor-token"))
                .andRespond(withSuccess());

        users.assignPatientToDoctor("Bearer doctor-token", child);
        server.verify();
    }

    @Test
    void patientNeedsCurrentApprovalForTheChildInThePath() {
        server.expect(requestTo(approvalUrl))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "true",
                        MediaType.APPLICATION_JSON
                ));
        server.expect(requestTo(approvalUrl))
                .andRespond(withSuccess(
                        "false",
                        MediaType.APPLICATION_JSON
                ));
        Jwt parent = token("PATIENT");
        controller.getPatientOverview(
                child,
                parent
        );
        assertThrows(
                AccessDeniedException.class,
                () -> controller.getPatientOverview(
                        child,
                        parent
                )
        );
        verify(
                folders,
                times(1)
        ).getPatientMedicalFolderOverview(child, null);
        server.verify();
    }

    @Test
    void missingEndpointOrEmptyReplyCannotGrantAccess() {
        server.expect(requestTo(approvalUrl))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(requestTo(approvalUrl))
                .andRespond(withNoContent());
        for (int i = 0; i < 2; i++) {
            var error = assertThrows(
                    ResponseStatusException.class,
                    () -> controller.getPatientMedicalFolder(
                            child,
                            token("PATIENT")
                    )
            );
            assertEquals(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    error.getStatusCode()
            );
        }
        verifyNoInteractions(folders);
        server.verify();
    }

    @Test
    void doctorsUseActiveCareAndOtherRolesAreDenied() {
        String careUrl = baseUrl + "/internal/doctors/" + caller + "/patients/" + child + "/active";
        server.expect(requestTo(careUrl))
                .andRespond(withSuccess(
                        "true",
                        MediaType.APPLICATION_JSON
                ));
        server.expect(requestTo(careUrl))
                .andRespond(withSuccess(
                        "false",
                        MediaType.APPLICATION_JSON
                ));
        Jwt doctor = token("DOCTOR");
        controller.getPatientMedicalFolder(
                child,
                doctor
        );
        assertThrows(
                AccessDeniedException.class,
                () -> controller.getPatientMedicalFolder(
                        child,
                        doctor
                )
        );
        assertThrows(
                AccessDeniedException.class,
                () -> controller.getPatientMedicalFolder(
                        child,
                        token("ADMIN")
                )
        );
        verify(
                folders,
                times(1)
        ).getPatientMedicalFolder(child);
        server.verify();
    }
}
