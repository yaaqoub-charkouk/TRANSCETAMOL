package com.transcetamol.communicationservice.controller;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.transcetamol.communicationservice.security.NotificationProducerGuard;
import com.transcetamol.communicationservice.dto.NotificationDtos.*;
import com.transcetamol.communicationservice.service.NotificationCreationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/notifications")
public class InternalNotificationController {
    private final NotificationCreationService notifications;

    private final NotificationProducerGuard producers;

    @PostMapping
    public ResponseEntity<Item> create(@RequestHeader("X-Notification-Producer") String producerId,
                                       @AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody CreateRequest request) {
        if (!producers.authenticatedProducer(jwt).equals(producerId)) return ResponseEntity.status(403).build();
        var result = notifications.create(producerId, request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.notification());
    }
}
