package transcetamol.aiservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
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
}