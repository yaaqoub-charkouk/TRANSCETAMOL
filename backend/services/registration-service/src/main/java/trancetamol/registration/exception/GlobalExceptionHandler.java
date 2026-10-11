package trancetamol.registration.exception;

import java.util.Map;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleFieldsValidation(MethodArgumentNotValidException e){


           return ResponseEntity
           .badRequest()
           .body(Map.of("success", false,"message", 
           e.getBindingResult()
           .getFieldErrors()
           .stream()
           .findFirst()
           .map(DefaultMessageSourceResolvable::getDefaultMessage).orElse("invalid request")));

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleInvalidJson(HttpMessageNotReadableException e){
        return ResponseEntity
        .badRequest()
        .body(Map.of("success", false, "message", "invalid request"));
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Object> handleRestClientResponse(RestClientResponseException e){
        HttpStatusCode statusCode = e.getStatusCode();


        if (statusCode.value() == 400 || statusCode.value() == 409){
            return ResponseEntity.status(statusCode.value())
                    .body(Map.of(
                            "success", false,
                            "message", e.getResponseBodyAsString()
                    ));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "message", "Registration service failed"));
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<Object> handleNullPointerException(NullPointerException e){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "message", "Registration service failed"));
    }
    
}
