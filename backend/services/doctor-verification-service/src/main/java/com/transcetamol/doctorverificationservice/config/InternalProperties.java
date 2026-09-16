package com.transcetamol.doctorverificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.internal")
public class InternalProperties {

    private List<String> allowedServiceIds = new ArrayList<>(List.of(
        "api-gateway", "user-service", "clinical-service",
        "communication-service", "administration-service"
    ));
}