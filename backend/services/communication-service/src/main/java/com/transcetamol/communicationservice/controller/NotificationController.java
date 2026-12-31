package com.transcetamol.communicationservice.controller;

import com.transcetamol.communicationservice.dto.NotificationDtos.InboxPage;
import com.transcetamol.communicationservice.dto.NotificationDtos.ReadResponse;
import com.transcetamol.communicationservice.security.ChatActor;
import com.transcetamol.communicationservice.service.NotificationInboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationInboxService inbox;

    @GetMapping
    public InboxPage list(Principal principal,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "20") int size) {
        return inbox.list(ChatActor.deliveryUserId(principal), page, size);
    }

    @PutMapping("/{notificationId}/read")
    public ReadResponse markRead(Principal principal, @PathVariable UUID notificationId) {
        return inbox.markRead(ChatActor.deliveryUserId(principal), notificationId);
    }
}
