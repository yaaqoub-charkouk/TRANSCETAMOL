package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.dto.ChatContactResponse;
import com.transcetamol.userservice.models.DoctorPatient;
import com.transcetamol.userservice.models.DoctorPatientId;
import com.transcetamol.userservice.models.enums.DoctorPatientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("select dp.patientId from DoctorPatient dp where dp.doctorId = :id and dp.friendshipStatus = ACCEPTED")
    List<UUID> findAcceptedPatientIds(@Param("id") UUID doctorId);
    @Query("select dp.doctorId from DoctorPatient dp where dp.patientId = :id and dp.friendshipStatus = ACCEPTED")
    List<UUID> findAcceptedDoctorIds(@Param("id") UUID patientId);

    List<DoctorPatient> findByDoctorId(UUID doctorId);
    @Query(value = """
            select dp from DoctorPatient dp join User u on u.id = dp.patientId
            where dp.doctorId = :doctorId and dp.status is not null
              and (:search = '' or lower(u.firstName) like concat('%', :search, '%')
                   or lower(u.lastName) like concat('%', :search, '%'))
              and (:filterStatus = false or dp.status = :status)
              and (:filterPrimaryDoctor = false or dp.primaryDoctor = :primaryDoctor)
            order by dp.assignedAt desc, dp.patientId
            """, countQuery = """
            select count(dp) from DoctorPatient dp join User u on u.id = dp.patientId
            where dp.doctorId = :doctorId and dp.status is not null
              and (:search = '' or lower(u.firstName) like concat('%', :search, '%')
                   or lower(u.lastName) like concat('%', :search, '%'))
              and (:filterStatus = false or dp.status = :status)
              and (:filterPrimaryDoctor = false or dp.primaryDoctor = :primaryDoctor)
            """)
    Page<DoctorPatient> findDoctorPatients(
            @Param("doctorId") UUID doctorId,
            @Param("search") String search,
            @Param("filterStatus") boolean filterStatus,
            @Param("status") DoctorPatientStatus status,
            @Param("filterPrimaryDoctor") boolean filterPrimaryDoctor,
            @Param("primaryDoctor") Boolean primaryDoctor,
            Pageable pageable);
    List<DoctorPatient> findByPatientIdAndStatusIsNotNull(UUID patientId);
    List<DoctorPatient> findByPatientIdAndStatus(UUID patientId, DoctorPatientStatus status);
    List<DoctorPatient> findByDoctorIdAndFriendshipStatus(UUID doctorId, com.transcetamol.userservice.models.enums.FriendshipStatus status);
    List<DoctorPatient> findByPatientIdAndFriendshipStatus(UUID patientId, com.transcetamol.userservice.models.enums.FriendshipStatus status);
    List<DoctorPatient> findByPatientId(UUID patientId);
    Optional<DoctorPatient> findByDoctorIdAndPatientId(UUID doctorId, UUID patientId);
    boolean existsByDoctorIdAndPatientId(UUID doctorId, UUID patientId);
    boolean existsByDoctorIdAndPatientIdAndStatus(UUID doctorId, UUID patientId, DoctorPatientStatus status);
}
