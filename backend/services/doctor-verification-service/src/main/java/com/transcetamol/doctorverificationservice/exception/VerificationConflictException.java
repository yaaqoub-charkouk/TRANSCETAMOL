package com.transcetamol.doctorverificationservice.exception;

public class VerificationConflictException extends RuntimeException {
    public VerificationConflictException(String message) {
        super(message);
    }
}