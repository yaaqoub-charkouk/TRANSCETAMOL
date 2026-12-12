package com.transcetamol.userservice.service;

import com.transcetamol.userservice.dto.ChatContactResponse;
import com.transcetamol.userservice.dto.FriendResponse;
import com.transcetamol.userservice.models.DoctorPatient;
import com.transcetamol.userservice.models.enums.FriendshipStatus;
import com.transcetamol.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FriendshipService {
    private final UserRepository users;
    private final DoctorProfileRepository doctors;
    private final PatientProfileRepository patients;
    private final DoctorPatientRepository relationships;

    private DoctorPatient lockedPair(UUID doctor, UUID patient) {
        if (doctor.equals(patient)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Self friendship is not allowed");
        users.findForUpdate(patient).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        if (!doctors.existsByUserId(doctor) || !patients.existsByUserId(patient))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor or patient profile not found");
        return relationships.findByDoctorIdAndPatientId(doctor, patient).orElse(null);
    }

    @Transactional
    public void request(UUID patient, UUID doctor) {
        var pair = lockedPair(doctor, patient);
        if (pair == null) {
            pair = new DoctorPatient();
            pair.setDoctorId(doctor); pair.setPatientId(patient);
        }
        if (pair.getFriendshipStatus() == FriendshipStatus.NONE) pair.setFriendshipStatus(FriendshipStatus.PENDING);
        relationships.save(pair);
    }

    @Transactional
    public void accept(UUID doctor, UUID patient) {
        var pair = lockedPair(doctor, patient);
        if (pair == null || pair.getFriendshipStatus() == FriendshipStatus.NONE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No pending friendship request");
        pair.setFriendshipStatus(FriendshipStatus.ACCEPTED);
    }

    @Transactional
    public void remove(UUID doctor, UUID patient) {
        var pair = lockedPair(doctor, patient);
        if (pair != null) pair.setFriendshipStatus(FriendshipStatus.NONE);
    }

    @Transactional(readOnly = true)
    public List<ChatContactResponse> getPatientChatContacts(UUID patientId) {
        return relationships.findPatientChatContacts(patientId);
    }

    @Transactional(readOnly = true)
    public List<FriendResponse> list(UUID caller, boolean doctor, FriendshipStatus status) {
        if (status != FriendshipStatus.ACCEPTED && status != FriendshipStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be ACCEPTED or PENDING");
        var pairs = doctor ? relationships.findByDoctorIdAndFriendshipStatus(caller, status)
                : relationships.findByPatientIdAndFriendshipStatus(caller, status);
        var ids = pairs.stream().map(p -> doctor ? p.getPatientId() : p.getDoctorId()).toList();
        var people = new HashMap<UUID, com.transcetamol.userservice.models.User>();
        users.findAllById(ids).forEach(user -> people.put(user.getId(), user));
        return ids.stream().filter(people::containsKey).map(id -> {
            var user = people.get(id);
            return new FriendResponse(id, user.getFirstName(), user.getLastName(), user.getProfilePictureId(), status);
        }).toList();
    }

    @Transactional(readOnly = true)
    public boolean allAccepted(UUID caller, boolean doctor, List<UUID> targets) {
        if (targets == null || targets.isEmpty() || targets.size() > 100 || targets.stream().anyMatch(java.util.Objects::isNull))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supply 1 to 100 user IDs");
        var accepted = new HashSet<>( (doctor ? relationships.findByDoctorIdAndFriendshipStatus(caller, FriendshipStatus.ACCEPTED)
                : relationships.findByPatientIdAndFriendshipStatus(caller, FriendshipStatus.ACCEPTED))
                .stream().map(p -> doctor ? p.getPatientId() : p.getDoctorId()).toList());
        return accepted.containsAll(targets);
    }
}
