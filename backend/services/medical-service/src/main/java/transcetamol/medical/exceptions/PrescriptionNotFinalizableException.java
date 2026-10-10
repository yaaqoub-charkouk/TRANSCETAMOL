package transcetamol.medical.exceptions;

public class PrescriptionNotFinalizableException extends RuntimeException {

    public PrescriptionNotFinalizableException() {
        super("Only draft prescriptions can be finalized");
    }
}