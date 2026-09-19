package transcetamol.medical.exceptions;

public class PrescriptionNotFoundException extends RuntimeException {

    public PrescriptionNotFoundException() {

        super("Prescription Not Found");
    }
}
