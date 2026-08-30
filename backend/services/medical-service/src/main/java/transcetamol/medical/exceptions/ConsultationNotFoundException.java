package transcetamol.medical.exceptions;



public class ConsultationNotFoundException extends RuntimeException {

    public ConsultationNotFoundException() {

        super("Consultation Not Found .");
    }
}
