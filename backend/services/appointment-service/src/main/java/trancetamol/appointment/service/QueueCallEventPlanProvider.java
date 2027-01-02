package trancetamol.appointment.service;


import java.util.List;
import java.util.Map;
import java.util.UUID;


public interface QueueCallEventPlanProvider {

    EventPlan prepare(QueueCallOutboxStore.ClaimedEvent event);

    record EventPlan(
            List<UUID> affectedPatientIds,
            Map<String, Object> secretaryData,
            Map<String, Object> patientData
    ) {}
}