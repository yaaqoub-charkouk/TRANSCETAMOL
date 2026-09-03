package com.transcetamol.doctorverificationservice.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(VerificationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(VerificationNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "verification:not-found", ex.getMessage());
    }

    @ExceptionHandler(VerificationValidationException.class)
    public ResponseEntity<ProblemDetail> handleValidation(VerificationValidationException ex) {
        return problem(HttpStatus.BAD_REQUEST, "verification:invalid-input", ex.getMessage());
    }

    @ExceptionHandler(VerificationRuleException.class)
    public ResponseEntity<ProblemDetail> handleRule(VerificationRuleException ex) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "verification:business-rule", ex.getMessage());
    }

    @ExceptionHandler({VerificationConflictException.class,
            OptimisticLockingFailureException.class,
            ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<ProblemDetail> handleConflict(Exception ex) {
        String message = ex instanceof VerificationConflictException
                ? ex.getMessage()
                : "Concurrent modification detected. Reload and retry.";
        return problem(HttpStatus.CONFLICT, "verification:conflict", message);
    }

    @ExceptionHandler(VerificationForbiddenException.class)
    public ResponseEntity<ProblemDetail> handleForbidden(VerificationForbiddenException ex) {
        return problem(HttpStatus.FORBIDDEN, "verification:forbidden", ex.getMessage());
    }

    @ExceptionHandler(VerificationUnauthorizedException.class)
    public ResponseEntity<ProblemDetail> handleUnauthorized(VerificationUnauthorizedException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "verification:unauthorized", ex.getMessage());
    }

    @ExceptionHandler(DependencyUnavailableException.class)
    public ResponseEntity<ProblemDetail> handleDependency(DependencyUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "verification:dependency-unavailable", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(", "));
        return problem(HttpStatus.BAD_REQUEST, "verification:invalid-input", message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ProblemDetail> handleMalformedRequest(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "verification:malformed-request", ex.getMessage());
    }

    @ExceptionHandler({MissingRequestHeaderException.class, ServletRequestBindingException.class})
    public ResponseEntity<ProblemDetail> handleMissingHeader(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "verification:missing-header", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(Exception ex) {
        log.error("Unhandled exception", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "verification:internal-error",
                "An unexpected error occurred. Please try again later.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResource(NoResourceFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "verification:not-found",
                "The requested resource or endpoint does not exist.");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setType(URI.create("https://transcetamol.com/problems/" + title));
        return ResponseEntity.status(status).body(pd);
    }
}