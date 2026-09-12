package transcetamol.medical.exceptions;

public class ConsultationAlreadyOpenException extends RuntimeException {

    public ConsultationAlreadyOpenException(String message) {

        super("Consultation Already Open");
    }
}
