package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.PhoneVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PhoneVerificationRepository extends JpaRepository<PhoneVerification, UUID> {}
