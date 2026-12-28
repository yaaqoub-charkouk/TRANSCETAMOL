package com.transcetamol.communicationservice.service;

import com.transcetamol.communicationservice.dto.NotificationDtos.Target;
import com.transcetamol.communicationservice.dto.PatientDashboardDtos.Messages;
import com.transcetamol.communicationservice.dto.PatientDashboardDtos.NotificationItem;
import com.transcetamol.communicationservice.dto.PatientDashboardDtos.Notifications;
import com.transcetamol.communicationservice.dto.PatientDashboardDtos.Response;
import com.transcetamol.communicationservice.models.Notification;
import com.transcetamol.communicationservice.models.ParticipantRole;
import com.transcetamol.communicationservice.repository.MessageRepository;
import com.transcetamol.communicationservice.repository.NotificationRepository;
import com.transcetamol.communicationservice.security.ChatActor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class PatientDashboardService {
    private final NotificationRepository notifications;
    private final MessageRepository messages;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Response get(ChatActor actor) {
        actor.require(ParticipantRole.PATIENT);
        var patientId = actor.userId();
        long unreadNotifications = notifications.countByRecipientIdAndReadAtIsNull(patientId);
        var latest = notifications.findTop5ByRecipientIdOrderByCreatedAtDescNotificationIdDesc(patientId)
                .stream().map(this::item).toList();
        long unreadMessages = messages.countUnreadDoctorMessagesForPatient(patientId);
        return new Response(new Notifications(unreadNotifications, latest), new Messages(unreadMessages));
    }

    private NotificationItem item(Notification notification) {
        var target = notification.getTargetType() == null ? null
                : new Target(notification.getTargetType(), notification.getTargetId());
        return new NotificationItem(notification.getNotificationId(), notification.getType(), notification.getTitle(),
                utc(notification.getCreatedAt()), utc(notification.getReadAt()), target);
    }

    private LocalDateTime utc(Instant time) {
        return time == null ? null : LocalDateTime.ofInstant(time, ZoneOffset.UTC);
    }
}
