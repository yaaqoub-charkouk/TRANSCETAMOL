package transcetamol.medical.exceptions;

public class ConsultationClosedException extends RuntimeException {
    public ConsultationClosedException() {
        super("Consultation Closed: you can not modify a closed consultation it's archived now .");
    }
}
