package trancetamol.registration.exception;

import java.util.Map;

// import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidation(MethodArgumentNotValidException e){


           return ResponseEntity.badRequest().body(Map.of("success", false,"message", 
           e.getBindingResult()
           .getFieldErrors()
           .stream()
           .findFirst()
           .map(error -> error.getDefaultMessage()).orElse("invalid request")));

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleInvalidJson(HttpMessageNotReadableException e){
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "invalid request"));
    }
    
}
