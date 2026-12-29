package com.transcetamol.doctorverificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.integration")
public class ServiceIntegrationProperties {

    private String userServiceUri = "http://localhost:8082";
    private String fileServiceUri = "http://localhost:8081";
    private String fileTokenUri = "http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/token";
    private String fileClientId = "doctor-verification-service";
    private String fileClientSecret = "";
    private String authAccessEndpoint = "http://localhost:8087/internal/auth/doctor-access";
    private String communicationEventsEndpoint = "http://localhost:8084/internal/notifications";
    private String notificationProducerId = "doctor_verification_service";
}
