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
    private String aiEndpoint = "";
    private String aiServiceToken = "";
    private String userServiceToken = "";
    private List<String> allowedOrigins = List.of("http://localhost:5173");
    private Duration connectTimeout = Duration.ofSeconds(2);
    private Duration readTimeout = Duration.ofSeconds(10);
}
