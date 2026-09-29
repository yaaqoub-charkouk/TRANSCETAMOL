package transcetamol.medical.exceptions;

public class PrescriptionNotEditableException extends RuntimeException {

    public PrescriptionNotEditableException() {
        super("Only draft prescriptions can be modified");
    }
}