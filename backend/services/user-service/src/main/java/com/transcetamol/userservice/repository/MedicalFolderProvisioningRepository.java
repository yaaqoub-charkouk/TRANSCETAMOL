package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.MedicalFolderProvisioning;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicalFolderProvisioningRepository extends JpaRepository<MedicalFolderProvisioning, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from MedicalFolderProvisioning p where p.userId = :userId")
    Optional<MedicalFolderProvisioning> findForUpdate(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from MedicalFolderProvisioning p where p.completedAt is null and p.nextAttemptAt <= :now order by p.nextAttemptAt")
    List<MedicalFolderProvisioning> findDue(@Param("now") Instant now, Pageable page);
}
