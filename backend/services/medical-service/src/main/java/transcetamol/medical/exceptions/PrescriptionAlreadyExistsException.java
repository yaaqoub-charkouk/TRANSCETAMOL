package transcetamol.medical.exceptions;

public class PrescriptionAlreadyExistsException extends RuntimeException {

    public PrescriptionAlreadyExistsException() {
        super("A prescription already exists for this consultation");
    }
}