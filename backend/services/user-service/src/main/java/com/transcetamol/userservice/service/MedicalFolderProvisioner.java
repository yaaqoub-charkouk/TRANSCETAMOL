package com.transcetamol.userservice.service;

import com.transcetamol.userservice.client.MedicalFolderClient;
import com.transcetamol.userservice.repository.MedicalFolderProvisioningRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "medical-folder.provisioning-enabled", havingValue = "true", matchIfMissing = true)
public class MedicalFolderProvisioner {
    private final MedicalFolderProvisioningRepository tasks;
    private final MedicalFolderClient client;

    @Scheduled(fixedDelayString = "${medical-folder.retry-delay-ms:15000}")
    @Transactional
    public void provisionPending() {
        for (var task : tasks.findDue(Instant.now(), PageRequest.of(0, 10))) {
            try {
                if (task.getMedicalFolderId() == null) {
                    task.setMedicalFolderId(client.create(task.getUserId()));
                }
                if (task.getBloodType() != null) {
                    client.updateBloodGroup(task.getUserId(), task.getBloodType());
                }
                task.setCompletedAt(Instant.now());
            } catch (RuntimeException ex) {
                task.setAttempts(Math.min(task.getAttempts() + 1, 1000));
                task.setNextAttemptAt(Instant.now().plusSeconds(Math.min(300, 15L << Math.min(task.getAttempts() - 1, 5))));
                log.warn("Medical folder synchronization pending for user {}; attempt {}; failure {}",
                        task.getUserId(), task.getAttempts(), ex.getClass().getSimpleName());
            }
        }
    }
}
