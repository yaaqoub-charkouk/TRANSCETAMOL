
package trancetamol.appointment.exceptions;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

// 400 - Invalid DTO fields (@NotEmpty, @NotNull, etc.)
// 400 - Bean Validation outside @RequestBody DTOs
// Preserve status codes thrown from services, such as 404/409
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(
            Instant timestamp,
            int status,
            String error,
            String message,
            Map<String, String> details
    ) {}

    private ResponseEntity<ApiError> response(
            HttpStatus status,
            String message,
            Map<String, String> details
    ) {
        return ResponseEntity.status(status).body(
                new ApiError(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        details
                )
        );
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.merge(
                        error.getField(),
                        error.getDefaultMessage() == null
                                ? "Invalid value"
                                : error.getDefaultMessage(),
                        (first, second) -> first + "; " + second
                )
        );

        return response(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                errors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
            HttpMessageNotReadableException ex
    ) {
        return response(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON body or unsupported field value",
                null
        );
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex
    ) {
        return response(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                null
        );
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex
    ) {
        String message = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.joining("; "));

        return response(
                HttpStatus.BAD_REQUEST,
                message,
                null
        );
    }

    @ExceptionHandler(MissingConfigurationException.class)
    public ResponseEntity<ApiError> handleMissingConfiguration(
            MissingConfigurationException ex
    ) {
        return response(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                null
        );
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(
            ResponseStatusException ex
    ) {
        int code = ex.getStatusCode().value();

        return ResponseEntity.status(ex.getStatusCode()).body(
                new ApiError(
                        Instant.now(),
                        code,
                        ex.getStatusCode().toString(),
                        ex.getReason() == null
                                ? "Request could not be completed"
                                : ex.getReason(),
                        null
                )
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDatabaseConflict(
            DataIntegrityViolationException ex
    ) {
        return response(
                HttpStatus.CONFLICT,
                "Database constraint violation",
                null
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            Exception ex
    ) {
        return response(
                HttpStatus.FORBIDDEN,
                "Access Denied",
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(
            Exception ex
    ) {
        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred",
                null
        );
    }

}
