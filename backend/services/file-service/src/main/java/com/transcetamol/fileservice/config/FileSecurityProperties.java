package com.transcetamol.fileservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.file.security")
public class FileSecurityProperties {
    private String issuer = "http://localhost:9090/realms/ft_transcetamol";
    private String jwkSetUri = "http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/certs";
    private String verificationClientId = "doctor_verification_service";
    private String metadataRoleClientId = "user_service";
    private List<String> allowedOrigins = List.of("http://localhost:5173");
}
