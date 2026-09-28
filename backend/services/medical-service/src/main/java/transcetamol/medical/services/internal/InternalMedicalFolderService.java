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




}
