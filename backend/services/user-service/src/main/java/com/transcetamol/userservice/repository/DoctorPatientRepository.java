package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.dto.ChatContactResponse;
import com.transcetamol.userservice.models.DoctorPatient;
import com.transcetamol.userservice.models.DoctorPatientId;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorPatientRepository extends JpaRepository<DoctorPatient, DoctorPatientId> {
    @Query("""
            select new com.transcetamol.userservice.dto.ChatContactResponse(
                u.id, u.firstName, u.lastName, u.profilePictureId, dp.status)
            from DoctorPatient dp join User u on u.id = dp.doctorId
            where dp.patientId = :patientId and (dp.status = ACTIVE or dp.friendshipStatus = ACCEPTED)
            order by u.lastName, u.firstName, u.id
            """)
    List<ChatContactResponse> findPatientChatContacts(@Param("patientId") UUID patientId);

    List<DoctorPatient> findByDoctorId(UUID doctorId);
    List<DoctorPatient> findByDoctorIdAndStatusIsNotNull(UUID doctorId);
    List<DoctorPatient> findByPatientIdAndStatusIsNotNull(UUID patientId);
    List<DoctorPatient> findByPatientIdAndStatus(UUID patientId, DoctorPatientStatus status);
    List<DoctorPatient> findByDoctorIdAndFriendshipStatus(UUID doctorId, com.transcetamol.userservice.models.enums.FriendshipStatus status);
    List<DoctorPatient> findByPatientIdAndFriendshipStatus(UUID patientId, com.transcetamol.userservice.models.enums.FriendshipStatus status);
    List<DoctorPatient> findByPatientId(UUID patientId);
    Optional<DoctorPatient> findByDoctorIdAndPatientId(UUID doctorId, UUID patientId);
    boolean existsByDoctorIdAndPatientId(UUID doctorId, UUID patientId);
    boolean existsByDoctorIdAndPatientIdAndStatus(UUID doctorId, UUID patientId, DoctorPatientStatus status);
}
