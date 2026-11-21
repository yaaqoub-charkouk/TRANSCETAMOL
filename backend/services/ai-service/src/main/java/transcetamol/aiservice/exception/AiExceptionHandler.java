package transcetamol.aiservice.exception;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import transcetamol.aiservice.controller.AiChatController;
import transcetamol.aiservice.dto.ApiError;

@Slf4j
@RestControllerAdvice(assignableTypes = AiChatController.class)
public class AiExceptionHandler {

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleUnusableResponse() {
        log.info("AI response is no longer writable.");
    }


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

    // generic exception after we start response streaming (status and header alredy sent);
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedError(
            Exception exception,
            HttpServletResponse response
    ) {
        if (response.isCommitted()) {
            log.debug("Cannot send an error response: response already committed.");
            return null;
        }

        log.error("AI chat request failed. Exception type: {}",
                exception.getClass().getName());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(new ApiError(
                        "AI_REQUEST_FAILED",
                        "Unable to complete your request. Please try again later."
                ));
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(
            ResponseStatusException exception
    ) {
        String code = exception.getStatusCode().value() == 429
                ? "RATE_LIMIT_EXCEEDED"
                : "REQUEST_ERROR";

        String message = exception.getReason() != null
                ? exception.getReason()
                : "The request could not be processed.";

        return ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders())
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ApiError(code, message));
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