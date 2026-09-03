package com.transcetamol.doctorverificationservice.exception;

public class VerificationForbiddenException extends RuntimeException {
    public VerificationForbiddenException(String message) {
        super(message);
    }
}