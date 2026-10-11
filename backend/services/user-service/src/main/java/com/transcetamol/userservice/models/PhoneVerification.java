package com.transcetamol.userservice.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "phone_otp_challenges")
@Getter
@Setter
public class PhoneVerification {
    @Id
    private UUID userId;
    private String phoneNumber;
    private String codeHash;
    private String nonce;
    private Instant expiresAt;
    private Instant lastSentAt;
    private Instant windowStartedAt;
    private int sends;
    private int attempts;
}
