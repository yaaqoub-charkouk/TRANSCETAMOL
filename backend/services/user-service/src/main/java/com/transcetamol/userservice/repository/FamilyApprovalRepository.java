package com.transcetamol.userservice.repository;
import com.transcetamol.userservice.models.FamilyApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FamilyApprovalRepository extends JpaRepository<FamilyApproval, UUID> {}
