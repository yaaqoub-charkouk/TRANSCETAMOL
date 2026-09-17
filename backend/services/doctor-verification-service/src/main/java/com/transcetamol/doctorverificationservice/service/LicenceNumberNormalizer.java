package com.transcetamol.doctorverificationservice.service;

import java.util.Locale;

public final class LicenceNumberNormalizer {

    private LicenceNumberNormalizer() {
    }

    /**
     * Licence numbers are normalized consistently before comparison:
     * trimmed, upper-cased, and stripped of whitespace and common separators.
     */
    public static String normalize(String licenceNumber) {
        if (licenceNumber == null) {
            return null;
        }
        return licenceNumber.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s\\-._/]", "");
    }
}