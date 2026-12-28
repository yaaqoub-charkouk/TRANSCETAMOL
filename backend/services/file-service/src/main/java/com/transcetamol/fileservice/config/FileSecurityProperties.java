package com.transcetamol.fileservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Getter
@Setter
@ConfigurationProperties(prefix = "app.file.security")
public class FileSecurityProperties {
    private String administrationClientId = "administration_service";
    private String issuer = "http://localhost:9090/realms/ft_transcetamol";
    private String jwkSetUri = "http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/certs";
    private String verificationClientId = "doctor_verification_service";
    private String verificationServiceAccount;
    private String metadataRoleClientId = "user_service";
}
