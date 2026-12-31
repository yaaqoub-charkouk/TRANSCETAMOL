package com.transcetamol.communicationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.notifications")
public class NotificationProperties {
    private Map<String, Producer> producers = new HashMap<>();

    @Getter
    @Setter
    public static class Producer {
        private String clientId;
        private Set<String> types = Set.of();
    }
}
