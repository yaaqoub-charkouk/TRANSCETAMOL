package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.SecretaryProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SecretaryProfileRepository extends JpaRepository<SecretaryProfile, UUID> {
    Optional<SecretaryProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}
