package transcetamol.medical.controllers;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import transcetamol.medical.config.SecurityConfig;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.security.JwtRoleExtractor;
import transcetamol.medical.services.MedicalRecordService;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MedicalRecordControllerTest {
    private AnnotationConfigWebApplicationContext context;
    private MockMvc mvc;
    private MedicalRecordService service;
    private final UUID id = UUID.randomUUID();
    private final UUID caller = UUID.randomUUID();

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    static class TestConfig {
        @Bean MedicalRecordService records() { return mock(MedicalRecordService.class); }
        @Bean JwtDecoder jwtDecoder() { return mock(JwtDecoder.class); }
        @Bean JwtRoleExtractor roles() { return new JwtRoleExtractor(); }
        @Bean MedicalRecordController controller(MedicalRecordService records, JwtRoleExtractor roles) {
            return new MedicalRecordController(records, roles);
        }
    }

    @BeforeEach
    void setup() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(TestConfig.class, SecurityConfig.class);
        context.refresh();
        service = context.getBean(MedicalRecordService.class);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
    }

    @AfterEach
    void close() { context.close(); }

    @ParameterizedTest
    @ValueSource(strings = {"allergies", "prescriptions", "treatments", "vaccinations", "reports"})
    void unauthenticatedRequestsCannotReachService(String category) throws Exception {
        mvc.perform(get("/api/medical/" + category + "/" + id)).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PATIENT", "DOCTOR"})
    void routesPassJwtIdentityAndRoleToService(String roleName) throws Exception {
        Role role = Role.valueOf(roleName);
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "RS256")
                .subject(caller.toString()).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60))
                .claim("realm_access", Map.of("roles", List.of(roleName))).build();
        when(context.getBean(JwtDecoder.class).decode("test-token")).thenReturn(jwt);
        for (String category : List.of("allergies", "prescriptions", "treatments", "vaccinations", "reports")) {
            mvc.perform(get("/api/medical/" + category + "/" + id)
                    .header("Authorization", "Bearer test-token")).andExpect(status().isOk());
        }
        verify(service).getAllergy(id, caller, role);
        verify(service).getPrescription(id, caller, role);
        verify(service).getTreatment(id, caller, role);
        verify(service).getVaccination(id, caller, role);
        verify(service).getMedicalReport(id, caller, role);
    }
}
