package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.ResponsibleProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResponsibleProfileRepository extends JpaRepository<ResponsibleProfile, UUID> {
    Optional<ResponsibleProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}
