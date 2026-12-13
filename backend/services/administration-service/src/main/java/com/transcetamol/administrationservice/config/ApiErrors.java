package com.transcetamol.administrationservice.config;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ProblemDetail> dependency(RestClientException error) {
        var status = error instanceof RestClientResponseException response && response.getStatusCode().value() == 404
                ? HttpStatus.BAD_REQUEST : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status,
                status == HttpStatus.BAD_REQUEST ? "Referenced file or user was not found or is not accessible" : "Dependency unavailable; retry the same request"));
    }
}
