package com.transcetamol.userservice.service;

import com.transcetamol.userservice.exception.UserValidationException;

public final class PhoneNumbers {
    private PhoneNumbers() {}
    public static String normalize(String value) {
        String phone = value == null ? "" : value.replaceAll("[\\s()-]", "");
        if (!phone.matches("\\+[1-9][0-9]{7,14}")) {
            throw new UserValidationException("Use international phone format, for example +212612345678");
        }
        return phone;
    }
}
