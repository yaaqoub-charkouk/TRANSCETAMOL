package trancetamol.appointment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import trancetamol.appointment.repositories.DoctorSchedulePolicyRepository;

import java.util.List;
import java.util.UUID;

//ADTODO: WHAT IS @Slf4j
@Slf4j
@Component
@RequiredArgsConstructor
public class RollingSlotGenerationScheduler {

    private final DoctorSchedulePolicyRepository policyRepository;
    private final DoctorSlotGenerationJob generationJob;

    @Scheduled(
            cron = "0 5 0 * * *",
            zone = "Africa/Casablanca"
    )
    public void generateRollingSlots() {

        log.info("Starting rolling slot generation");

        List<UUID> doctorIds =
                policyRepository.findAllConfiguredDoctorIds();

        int totalGenerated = 0;

        for (UUID doctorId : doctorIds) {
            try {
                int generated =
                        generationJob.generateForDoctor(doctorId);

                totalGenerated += generated;

                log.info(
                        "Doctor {}: generated {} slots",
                        doctorId,
                        generated
                );

            } catch (Exception e) {
                log.error(
                        "Failed to generate slots for doctor {}",
                        doctorId,
                        e
                );
            }
        }

        log.info(
                "Rolling generation finished. Total new slots: {}",
                totalGenerated
        );
    }
//ADTODO :     @EventListener(ApplicationReadyEvent.class)
    @EventListener(ApplicationReadyEvent.class)
    public void generateOnStartup() {
        generateRollingSlots();
    }
}