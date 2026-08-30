package transcetamol.medical.exceptions;





public class MedicalFolderNotFoundException extends RuntimeException {

    public MedicalFolderNotFoundException() {

        super("No medical folder was found for the authenticated patient.");
    }

}
