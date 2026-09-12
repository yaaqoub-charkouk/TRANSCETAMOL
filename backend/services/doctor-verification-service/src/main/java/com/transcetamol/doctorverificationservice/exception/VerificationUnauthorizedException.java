package com.transcetamol.doctorverificationservice.exception;

public class VerificationUnauthorizedException extends RuntimeException {
    public VerificationUnauthorizedException(String message) {
        super(message);
    }
}