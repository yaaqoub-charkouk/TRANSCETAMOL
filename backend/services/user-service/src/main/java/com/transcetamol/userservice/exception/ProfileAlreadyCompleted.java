package com.transcetamol.userservice.exception;

public class ProfileAlreadyCompleted extends RuntimeException {
    public ProfileAlreadyCompleted(String message) {

        super("Patient profile already completed: " + message);
    }
}
