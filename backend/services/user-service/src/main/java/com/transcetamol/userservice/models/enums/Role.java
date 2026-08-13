package com.transcetamol.userservice.models.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {

    DOCTOR,
    PATIENT,
    RESPONSIBLE,
    SECRETARY,
    ADMIN;

    @JsonCreator
    public static Role fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        try {
            return Role.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + value);
        }
    }
}
