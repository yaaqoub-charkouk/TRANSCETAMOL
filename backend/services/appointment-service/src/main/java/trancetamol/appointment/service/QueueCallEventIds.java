package trancetamol.appointment.service;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

public final class QueueCallEventIds {

    private QueueCallEventIds() {}

    public static UUID secretaryAction(UUID batchEventId) {
        return derive(batchEventId, "secretary-patient-called-v1");
    }

    public static UUID patientRefresh(UUID batchEventId) {
        return derive(batchEventId, "patient-queue-updated-v1");
    }

    public static UUID doctorRefresh(UUID batchEventId) {
        return derive(batchEventId, "doctor-queue-updated-v1");
    }

    private static UUID derive(UUID batchEventId, String eventKind) {
        Objects.requireNonNull(batchEventId, "Batch event ID is required");

        String identity = "appointment-service:queue-call:"
                + batchEventId
                + ":"
                + eventKind;

        return UUID.nameUUIDFromBytes(
                identity.getBytes(StandardCharsets.UTF_8)
        );
    }
}