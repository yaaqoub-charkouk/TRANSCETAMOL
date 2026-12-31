package com.transcetamol.communicationservice.security;

import org.springframework.security.oauth2.jwt.Jwt;
import com.transcetamol.communicationservice.config.NotificationProperties;
import com.transcetamol.communicationservice.exception.NotificationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationProducerGuard {
    private final NotificationProperties properties;

    public String authenticatedProducer(Jwt jwt) {
        String client = jwt.getClaimAsString("azp");
        if (client != null && ("service-account-" + client).equals(jwt.getClaimAsString("preferred_username"))) {
            for (var entry : properties.getProducers().entrySet()) {
                if (client.equals(entry.getValue().getClientId())) return entry.getKey();
            }
        }
        throw new NotificationException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Authorized producer required");
    }

    public String requireProducer(String producerId, String type) {
        var producer = producerId == null ? null : properties.getProducers().get(producerId);
        if (producerId == null || producerId.isBlank() || producerId.length() > 128
                || producer == null || !producer.getTypes().contains(type)) {
            throw new NotificationException(HttpStatus.FORBIDDEN, "NOTIFICATION_PRODUCER_FORBIDDEN",
                    "Unknown notification producer or disallowed notification type");
        }
        return producerId;
    }
}
