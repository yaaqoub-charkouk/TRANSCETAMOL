package com.transcetamol.userservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.transcetamol.userservice.exception.PhoneVerificationException;
import org.springframework.http.HttpStatus;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
import java.util.Locale;

@Component
public class PhoneOtpCodec {
    private final String secret;
    private final SecureRandom random = new SecureRandom();
    public PhoneOtpCodec(@Value("${phone-verification.hash-secret:}") String secret) { this.secret = secret; }
    public String generate() { return String.format(Locale.ROOT, "%06d", random.nextInt(1000000)); }
    public String hash(String context, String code) {
        if (secret.length() < 32) throw new PhoneVerificationException(HttpStatus.SERVICE_UNAVAILABLE,
                "OTP_NOT_CONFIGURED", "Backend OTP secret must contain at least 32 characters.");
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal((context + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) { throw new IllegalStateException("OTP hashing unavailable", ex); }
    }
    public boolean matches(String stored, String context, String code) {
        return MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8), hash(context, code).getBytes(StandardCharsets.UTF_8));
    }
}
