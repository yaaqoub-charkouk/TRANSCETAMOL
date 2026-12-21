package com.transcetamol.userservice.repository;

import com.transcetamol.userservice.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
