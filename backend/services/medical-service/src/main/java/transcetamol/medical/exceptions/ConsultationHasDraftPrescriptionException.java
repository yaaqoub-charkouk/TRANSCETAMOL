package transcetamol.medical.exceptions;

public class ConsultationHasDraftPrescriptionException
        extends RuntimeException {

    public ConsultationHasDraftPrescriptionException() {
        super("Finalize the draft prescription before closing the consultation");
    }
}