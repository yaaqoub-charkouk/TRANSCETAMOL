package com.transcetamol.doctorverificationservice.exception;

public class VerificationValidationException extends RuntimeException {
    public VerificationValidationException(String message) {
        super(message);
    }
}