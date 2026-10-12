package com.transcetamol.fileservice.exception;

public class RelationshipUnavailableException extends RuntimeException {
    public RelationshipUnavailableException() {
        super("Unable to verify the doctor-patient relationship. Please try again later.");
    }
}
