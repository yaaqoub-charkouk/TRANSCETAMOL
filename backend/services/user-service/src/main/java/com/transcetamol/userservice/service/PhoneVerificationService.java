package com.transcetamol.userservice.service;

import com.transcetamol.userservice.client.TraccarSmsClient;
import com.transcetamol.userservice.exception.*;
import com.transcetamol.userservice.models.*;
import com.transcetamol.userservice.models.enums.RegistrationStatus;
import com.transcetamol.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhoneVerificationService {
    @org.springframework.beans.factory.annotation.Value("${phone-verification.enabled:false}")
    private boolean enabled;
    private final UserRepository users;
    private final PhoneVerificationRepository challenges;
    private final TraccarSmsClient gateway;
    private final PhoneOtpCodec otp;

    public record Sent(String status, int expiresInSeconds, int resendAfterSeconds) {}
    public record Status(String phoneNumber, boolean verified) {}

    @Transactional(noRollbackFor = PhoneVerificationException.class)
    public Sent send(UUID userId, String rawPhone) {
        requireEnabled();
        String phone = PhoneNumbers.normalize(rawPhone);
        User user = lockUser(userId);
        if (user.isPhoneVerified() && phone.equals(user.getPhoneNumber())) {
            return new Sent("ALREADY_VERIFIED", 0, 0);
        }
        var now = Instant.now();
        var challenge = challenges.findById(userId).orElseGet(() -> {
            var created = new PhoneVerification(); created.setUserId(userId); return created;
        });
//        if (challenge.getLastSentAt() != null && now.isBefore(challenge.getLastSentAt().plusSeconds(15))) {
//            throw error(HttpStatus.TOO_MANY_REQUESTS, "RESEND_TOO_SOON", "Wait 15 seconds between SMS requests.");
//        }
        if (challenge.getWindowStartedAt() == null || !now.isBefore(challenge.getWindowStartedAt().plusSeconds(3600))) {
            challenge.setWindowStartedAt(now); challenge.setSends(0);
        }
//        if (challenge.getSends() >= 50) throw error(HttpStatus.TOO_MANY_REQUESTS, "SMS_LIMIT", "Maximum 50 SMS requests per hour.");
        String code = otp.generate();
        challenge.setNonce(UUID.randomUUID().toString());
        challenge.setPhoneNumber(phone);
        String hash = otp.hash(context(challenge), code);
        challenge.setCodeHash(null);
        challenge.setLastSentAt(now);
        challenge.setSends(challenge.getSends() + 1);
        challenge.setAttempts(0);
        challenge = challenges.saveAndFlush(challenge);
        gateway.send(phone, code);
        challenge.setCodeHash(hash);
        challenge.setExpiresAt(Instant.now().plusSeconds(300));
        return new Sent("ACCEPTED", 300, 60);
    }

    @Transactional(noRollbackFor = PhoneVerificationException.class)
    public Status check(UUID userId, String rawPhone, String code) {
        requireEnabled();
        String phone = PhoneNumbers.normalize(rawPhone);
        User user = lockUser(userId);
        var challenge = challenges.findById(userId).orElseThrow(() -> invalid());
        if (challenge.getCodeHash() == null || challenge.getExpiresAt() == null
                || !Instant.now().isBefore(challenge.getExpiresAt()) || challenge.getAttempts() >= 5) throw invalid();
        challenge.setAttempts(challenge.getAttempts() + 1);
        if (!phone.equals(challenge.getPhoneNumber()) || !otp.matches(challenge.getCodeHash(), context(challenge), code)) {
            if (challenge.getAttempts() >= 5) challenge.setCodeHash(null);
            throw invalid();
        }
        challenge.setCodeHash(null);
        user.setPhoneNumber(phone);
        user.setPhoneVerified(true);
        if (user.getRegistrationStatus() != RegistrationStatus.SUSPENDED) {
            user.setRegistrationStatus(user.isEmailVerified() && user.isProfileCompleted()
                    ? RegistrationStatus.ACTIVE : RegistrationStatus.PENDING);
        }
        return new Status(phone, true);
    }

    @Transactional(readOnly = true)
    public Status status(UUID userId) {
        User user = users.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        return new Status(user.getPhoneNumber(), user.isPhoneVerified());
    }
    private void requireEnabled() {
        if (!enabled) throw error(HttpStatus.SERVICE_UNAVAILABLE, "PHONE_VERIFICATION_DISABLED",
                "Phone verification is currently disabled. You can complete your profile without an SMS code.");
    }

    private User lockUser(UUID id) {
        return users.findForUpdate(id).orElseThrow(() -> new UserNotFoundException("User not found"));
    }
    private String context(PhoneVerification c) { return c.getUserId() + ":" + c.getPhoneNumber() + ":" + c.getNonce(); }
    private PhoneVerificationException invalid() { return error(HttpStatus.BAD_REQUEST, "INVALID_CODE", "Code invalid, expired or already used. Request a new code if needed."); }
    private PhoneVerificationException error(HttpStatus status, String code, String message) { return new PhoneVerificationException(status, code, message); }
}
