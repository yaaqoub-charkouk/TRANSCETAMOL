package com.transcetamol.doctorverificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.outbox")
public class OutboxProperties {

    private long pollIntervalMs = 15000L;
    private int batchSize = 20;
    private int maxAttempts = 10;
}