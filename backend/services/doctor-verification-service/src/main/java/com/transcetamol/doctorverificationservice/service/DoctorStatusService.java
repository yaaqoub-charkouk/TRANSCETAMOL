package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.models.DoctorVerification;
import com.transcetamol.doctorverificationservice.models.VerificationStatusHistory;
import com.transcetamol.doctorverificationservice.models.enums.ChangeActorType;
import com.transcetamol.doctorverificationservice.models.enums.DoctorVerificationStatus;
import com.transcetamol.doctorverificationservice.repository.DoctorVerificationRepository;
import com.transcetamol.doctorverificationservice.repository.VerificationStatusHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class DoctorStatusService {

    private final DoctorVerificationRepository doctorVerificationRepository;
    private final VerificationStatusHistoryRepository historyRepository;

    public DoctorStatusService(DoctorVerificationRepository doctorVerificationRepository,
                               VerificationStatusHistoryRepository historyRepository) {
        this.doctorVerificationRepository = doctorVerificationRepository;
        this.historyRepository = historyRepository;
    }

    public DoctorVerification getOrCreate(UUID doctorUserId) {
        return doctorVerificationRepository.findByDoctorUserId(doctorUserId)
                .orElseGet(() -> {
                    DoctorVerification dv = new DoctorVerification();
                    dv.setDoctorUserId(doctorUserId);
                    dv.setStatus(DoctorVerificationStatus.NOT_SUBMITTED);
                    return doctorVerificationRepository.save(dv);
                });
    }

    public void transitionTo(DoctorVerification dv, DoctorVerificationStatus newStatus,
                             ChangeActorType actorType, UUID actorUserId,
                             String reason, UUID sourceApplicationId) {
        DoctorVerificationStatus previous = dv.getStatus();
        dv.setStatus(newStatus);
        dv.setCurrentStatusSince(Instant.now());
        dv.setReason(reason);
        doctorVerificationRepository.save(dv);

        VerificationStatusHistory history = new VerificationStatusHistory();
        history.setDoctorVerificationId(dv.getId());
        history.setPreviousStatus(previous);
        history.setNewStatus(newStatus);
        history.setActorType(actorType);
        history.setActorUserId(actorUserId);
        history.setReason(reason);
        history.setSourceApplicationId(sourceApplicationId);
        historyRepository.save(history);
    }

    public boolean canUseDoctorFeatures(DoctorVerification dv) {
        return dv != null
                && dv.getStatus() == DoctorVerificationStatus.VERIFIED
                && Boolean.TRUE.equals(dv.getDoctorAccessDesired())
                && dv.getAccessSyncStatus() == com.transcetamol.doctorverificationservice.models.enums.DoctorAccessSyncStatus.SYNCED;
    }
}