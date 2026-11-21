package transcetamol.medical.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import transcetamol.medical.dto.error.ErrorBody;
import org.springframework.web.server.ResponseStatusException;




@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);



    @ExceptionHandler(ConsultationNotFoundException.class)
    public ResponseEntity<ErrorBody> handleConsultationNotFound(
            ConsultationNotFoundException exception
    ) {
        ErrorBody error = new ErrorBody(
                "CONSULTATION_NOT_FOUND",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(ConsultationAlreadyOpenException.class)
    public ResponseEntity<ErrorBody> handleConsultationAlreadyOpen(
            ConsultationAlreadyOpenException exception
    ) {
        ErrorBody error = new ErrorBody(
                "CONSULTATION_ALREADY_OPEN",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);

    }


    @ExceptionHandler(ConsultationClosedException.class)
    public ResponseEntity<ErrorBody> handleConsultationClosed(
            ConsultationClosedException exception
    ) {
        ErrorBody error = new ErrorBody(
                "CONSULTATION_CLOSED",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);

    }


    @ExceptionHandler(MedicalFolderNotFoundException.class)
    public ResponseEntity<ErrorBody> handleMedicalFolderNotFound(
            MedicalFolderNotFoundException exception
    ) {
        ErrorBody error = new ErrorBody(
                "MEDICAL_FOLDER_NOT_FOUND",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(DiagnosisNotFoundException.class)
    public ResponseEntity<ErrorBody> handleDiagnosisNotFound(
            DiagnosisNotFoundException exception
    ) {
        ErrorBody error = new ErrorBody(
                "DIAGNOSIS_NOT_FOUND",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(PrescriptionNotFoundException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionNotFound(
            PrescriptionNotFoundException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_NOT_FOUND",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(PrescriptionAlreadyExistsException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionAlreadyExists(
            PrescriptionAlreadyExistsException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_ALREADY_EXISTS",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);

    }


    @ExceptionHandler(PrescriptionItemNotFoundException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionItemNotFound(
            PrescriptionItemNotFoundException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_ITEM_NOT_FOUND",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        ErrorBody error = new ErrorBody(
                "VALIDATION_FAILED",
                "One or more request fields are invalid"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(error);
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorBody> handleUnreadableRequest(
            HttpMessageNotReadableException exception
    ) {
        ErrorBody error = new ErrorBody(
                "INVALID_REQUEST_BODY",
                "The request body is missing or contains invalid JSON or field values"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(error);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorBody> handleArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {
        ErrorBody error = new ErrorBody(
                "INVALID_PARAMETER",
                "A request parameter has an invalid format"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(error);
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorBody> handleAccessDenied(
            AccessDeniedException exception
    ) {
        ErrorBody error = new ErrorBody(
                "ACCESS_DENIED",
                "You do not have permission to perform this action"
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(error);
    }


    @ExceptionHandler(PrescriptionNotEditableException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionNotEditable(
            PrescriptionNotEditableException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_NOT_EDITABLE",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }


    @ExceptionHandler(PrescriptionNotFinalizableException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionNotFinalizable(
            PrescriptionNotFinalizableException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_NOT_FINALIZABLE",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }


    @ExceptionHandler(ConsultationIncompleteException.class)
    public ResponseEntity<ErrorBody> handleConsultationIncomplete(
            ConsultationIncompleteException exception
    ) {
        ErrorBody error = new ErrorBody(
                "CONSULTATION_INCOMPLETE",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }


    @ExceptionHandler(PrescriptionEmptyException.class)
    public ResponseEntity<ErrorBody> handlePrescriptionEmpty(
            PrescriptionEmptyException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRESCRIPTION_EMPTY",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }

    @ExceptionHandler(ConsultationHasDraftPrescriptionException.class)
    public ResponseEntity<ErrorBody> handleConsultationHasDraftPrescription(
            ConsultationHasDraftPrescriptionException exception
    ) {
        ErrorBody error = new ErrorBody(
                "CONSULTATION_HAS_DRAFT_PRESCRIPTION",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error);
    }


    @ExceptionHandler(PrimaryDiagnosisAlreadyExistsException.class)
    public ResponseEntity<ErrorBody> handlePrimaryDiagnosisAlreadyExists(
            PrimaryDiagnosisAlreadyExistsException exception
    ) {
        ErrorBody error = new ErrorBody(
                "PRIMARY_DIAGNOSIS_ALREADY_EXISTS",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }






    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorBody> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception
    ) {
        ErrorBody error = new ErrorBody(
                "METHOD_NOT_ALLOWED",
                "The HTTP method is not supported for this endpoint"
        );

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(exception.getHeaders())
                .body(error);
    }


    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorBody> handleDataIntegrityViolation( // breaking a database rule
                                                                   DataIntegrityViolationException exception
    ) {
        log.error("Unexpected database integrity violation", exception);

        ErrorBody error = new ErrorBody(
                "DATA_INTEGRITY_ERROR",
                "The operation could not be completed"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorBody> handleResponseStatus(
            ResponseStatusException exception
    ) {
        ErrorBody error = new ErrorBody(
                "REQUEST_ERROR",
                exception.getReason()
        );

        return ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders())
                .body(error);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleUnexpectedException(
            Exception exception
    ) {
        log.error("Unexpected error while processing request", exception);

        ErrorBody error = new ErrorBody(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }

    // like when user not found : throwed from the user service rest client .
    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ErrorBody> handleDownstreamNotFound(
            HttpClientErrorException.NotFound exception
    ) {
        log.warn("A dependent service returned HTTP 404");

        ErrorBody error = new ErrorBody(
                "RELATED_RESOURCE_NOT_FOUND",
                "A resource required to complete this request was not found."
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error);
    }


}