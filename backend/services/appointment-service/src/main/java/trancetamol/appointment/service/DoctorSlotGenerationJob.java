package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorSlotGenerationJob {

    private final SlotGenerationService slotGenerationService;

    @Transactional
    public int generateForDoctor(UUID doctorId) {
        return slotGenerationService.generateSlots(doctorId);
    }
}