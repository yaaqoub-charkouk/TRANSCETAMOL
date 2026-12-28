package com.transcetamol.administrationservice.family;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface FamilyRequestRepository extends JpaRepository<FamilyRequest, UUID> {
    List<FamilyRequest> findByParentIdOrderBySubmittedAtDesc(UUID parentId);
    List<FamilyRequest> findByStatusOrderBySubmittedAtAsc(FamilyDtos.Status status);
    long countByStatus(FamilyDtos.Status status);
    List<FamilyRequest> findTop5ByOrderBySubmittedAtDescIdAsc();
    org.springframework.data.domain.Slice<FamilyRequest> findByDecidedAtIsNotNullOrderByDecidedAtDescIdDesc(
            org.springframework.data.domain.Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from FamilyRequest r where r.id = :id")
    Optional<FamilyRequest> findForUpdate(@Param("id") UUID id);
}
