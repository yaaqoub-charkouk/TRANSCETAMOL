package com.transcetamol.administrationservice.config;
import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="family.integration")
@Getter @Setter
public class FamilyIntegrationProperties {
    private String userUrl = "http://localhost:8082";
    private String fileUrl = "http://localhost:8081";
    private String tokenUrl = "http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/token";
    private String clientId = "administration_service";
    private String clientSecret = "";
}
