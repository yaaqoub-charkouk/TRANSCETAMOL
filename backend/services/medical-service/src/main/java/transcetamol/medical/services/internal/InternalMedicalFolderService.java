package transcetamol.medical.services.internal;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import transcetamol.medical.dto.internal.CreatePatientMedicalFolderResponse;
import transcetamol.medical.enums.MedicalFolderStatus;
import transcetamol.medical.models.MedicalFolder;
import transcetamol.medical.repositories.MedicalFolderRepository;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import transcetamol.medical.dto.internal.UpdateBloodGroupRequest;
import transcetamol.medical.enums.BloodType;
import transcetamol.medical.enums.RhFactor;
import transcetamol.medical.enums.external.user_service.UserBloodType;
import transcetamol.medical.exceptions.MedicalFolderNotFoundException;

@RequiredArgsConstructor
@Service
public class InternalMedicalFolderService {

    private final MedicalFolderRepository medicalFolderRepository;




    @Transactional
    public CreatePatientMedicalFolderResponse createPatientMedicalFolder(
            UUID    patientId
    ) {

        Optional<MedicalFolder> existingMedicalFolder = medicalFolderRepository.findByPatientId(patientId);

        if (existingMedicalFolder.isPresent()) {

            MedicalFolder medicalFolder = existingMedicalFolder.get();
            
            return new CreatePatientMedicalFolderResponse(
                    medicalFolder.getId(),
                    medicalFolder.getPatientId()
            );
        }
        
        MedicalFolder newMedicalFolder = new MedicalFolder();

        LocalDateTime now = LocalDateTime.now();

        newMedicalFolder.setPatientId(patientId);
        newMedicalFolder.setStatus(MedicalFolderStatus.ACTIVE);
        // other fields must be setted after the profile completion

        newMedicalFolder.setCreatedAt(now);
        newMedicalFolder.setUpdatedAt(now);


        MedicalFolder savedMedicalFolder = medicalFolderRepository.save(newMedicalFolder);

        return new CreatePatientMedicalFolderResponse(
                savedMedicalFolder.getId(),
                savedMedicalFolder.getPatientId()
        );
    }


    @Transactional
    public void updateBloodGroup(
            UUID patientId,
            UpdateBloodGroupRequest request
    ) {
        MedicalFolder medicalFolder = medicalFolderRepository
                .findByPatientId(patientId)
                .orElseThrow(MedicalFolderNotFoundException::new);

        UserBloodType sourceBloodType = request.bloodType();

        BloodType bloodType = switch (sourceBloodType) {
            case APOSITIVE, ANEGATIVE -> BloodType.A;
            case BPOSITIVE, BNEGATIVE -> BloodType.B;
            case ABPOSITIVE, ABNEGATIVE -> BloodType.AB;
            case OPOSITIVE, ONEGATIVE -> BloodType.O;
            case UNKNOWN -> null;
        };

        RhFactor rhFactor = switch (sourceBloodType) {
            case APOSITIVE, BPOSITIVE, ABPOSITIVE, OPOSITIVE ->
                    RhFactor.POSITIVE;

            case ANEGATIVE, BNEGATIVE, ABNEGATIVE, ONEGATIVE ->
                    RhFactor.NEGATIVE;

            case UNKNOWN -> null;
        };

        medicalFolder.setBloodType(bloodType);
        medicalFolder.setRhFactor(rhFactor);
        medicalFolder.setUpdatedAt(LocalDateTime.now());
    }

}
