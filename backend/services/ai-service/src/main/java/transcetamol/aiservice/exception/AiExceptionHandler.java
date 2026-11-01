package transcetamol.aiservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import transcetamol.aiservice.controller.AiChatController;
import transcetamol.aiservice.dto.ApiError;

@Slf4j
@RestControllerAdvice(assignableTypes = AiChatController.class)
public class AiExceptionHandler {

    @ExceptionHandler(
            org.springframework.web.bind.MethodArgumentNotValidException.class
    )
    public ResponseEntity<ApiError> handleValidation() {
        return ResponseEntity.badRequest().body(
                new ApiError(
                        "INVALID_MESSAGE",
                        "Message must not be blank."
                )
        );
    }

    @ExceptionHandler(
            org.springframework.http.converter.HttpMessageNotReadableException.class
    )
    public ResponseEntity<ApiError> handleInvalidJson() {
        return ResponseEntity.badRequest().body(
                new ApiError(
                        "INVALID_REQUEST",
                        "Provide a valid JSON body containing a message."
                )
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedError(Exception exception) {
        log.error("AI chat request failed. Exception type: {}",
                exception.getClass().getName());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiError(
                        "AI_REQUEST_FAILED",
                        "Unable to complete your request. Please try again later."
                )
        );
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(
            ResponseStatusException exception
    ) {
        String message = exception.getReason() != null
                ? exception.getReason()
                : "The request could not be processed";

        return ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders())
                .body(new ApiError(
                        "REQUEST_ERROR",
                        message
                ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException exception
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError(
                        "ACCESS_DENIED",
                        "You do not have permission to perform this action."
                ));
    }

    // throwed by the medical service CLIENT
    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    public ResponseEntity<ApiError> handleDownstreamForbidden(
            HttpClientErrorException.Forbidden exception
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError(
                        "ACCESS_DENIED",
                        "You do not have permission to access the requested records."
                ));
    }
}