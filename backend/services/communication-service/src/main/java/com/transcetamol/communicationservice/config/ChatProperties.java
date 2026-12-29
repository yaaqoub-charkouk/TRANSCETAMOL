package com.transcetamol.communicationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.chat")
public class ChatProperties {
    private String userServiceUri = "http://localhost:8082";
    private String aiServiceUri = "";
    private Duration aiIdleTimeout = Duration.ofSeconds(120);
    private Duration aiMaxDuration = Duration.ofSeconds(330);
    private int aiMaxAnswerCharacters = 100000;
    private String userServiceToken = "";
    private String presenceClientId = "communication_service";
    private String presenceClientSecret = "";
    private String presenceTokenUri = "http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/token";
    private List<String> allowedOrigins = List.of("http://localhost:5173");
    private Duration connectTimeout = Duration.ofSeconds(2);
    private Duration readTimeout = Duration.ofSeconds(10);
}
