package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from User u where u.id = :id")
    Optional<User> findForUpdate(@org.springframework.data.repository.query.Param("id") UUID id);
    @org.springframework.data.jpa.repository.Query("""
        select new com.transcetamol.userservice.dto.FamilyDtos$Candidate(u.id, u.firstName, u.lastName, u.dateOfBirth)
        from User u where lower(u.firstName) = lower(:firstName) and lower(u.lastName) = lower(:lastName)
        and u.dateOfBirth = :dateOfBirth and exists (select p.id from PatientProfile p where p.userId = u.id)
        order by u.id
        """)
    List<com.transcetamol.userservice.dto.FamilyDtos.Candidate> findFamilyCandidates(
        @org.springframework.data.repository.query.Param("firstName") String firstName,
        @org.springframework.data.repository.query.Param("lastName") String lastName,
        @org.springframework.data.repository.query.Param("dateOfBirth") java.time.LocalDate dateOfBirth);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrCityContainingIgnoreCase(
        String firstname, String lastname, String city);

    @Query("""
        select u from User u
        where (lower(u.firstName) like lower(concat('%', :query, '%'))
            or lower(u.lastName) like lower(concat('%', :query, '%'))
            or lower(u.city) like lower(concat('%', :query, '%')))
        and ((:role = 'DOCTOR' and exists (select d.id from DoctorProfile d where d.userId = u.id))
            or (:role = 'PATIENT' and exists (select p.id from PatientProfile p where p.userId = u.id))
            or (:role = 'RESPONSIBLE' and exists (select r.id from ResponsibleProfile r where r.userId = u.id))
            or (:role = 'SECRETARY' and exists (select s.id from SecretaryProfile s where s.userId = u.id))
            or (:role = 'ADMIN' and exists (select a.id from AdminProfile a where a.userId = u.id)))
        """)
    List<User> searchByNameAndRole(@Param("query") String query, @Param("role") String role);
}
