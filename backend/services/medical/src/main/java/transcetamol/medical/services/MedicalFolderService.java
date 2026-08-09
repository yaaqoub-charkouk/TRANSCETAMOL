package transcetamol.medical.services;


import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import transcetamol.medical.dto.ConsultationResponse;
import transcetamol.medical.dto.PatientMedicalFolderResponse;
import transcetamol.medical.exceptions.MedicalFolderNotFoundException;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.MedicalFolder;
import transcetamol.medical.repositories.ConsultationRepository;
import transcetamol.medical.repositories.MedicalFolderRepository;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@@RequiredArgsConstructor
@Service
public class MedicalFolderService {

    private final MedicalFolderRepository   medicalFolderRepository;
    private final ConsultationRepository    consultationRepository;


//    public MedicalFolderService(MedicalFolderRepository medicalFolderRepository
//                                , ConsultationRepository consultationRepository) {
//        this.medicalFolderRepository = medicalFolderRepository;
//        this.consultationRepository = consultationRepository;
//    }


    public PatientMedicalFolderResponse getPatientMedicalFolder(UUID patientId)
    {
        MedicalFolder medicalFolder = medicalFolderRepository
                .findByPatientId(patientId)
                .orElseThrow(() -> new MedicalFolderNotFoundException()); // orElseThrow is an Optional class method


        return new PatientMedicalFolderResponse(
                medicalFolder.getBloodType(),
                medicalFolder.getRhFactor(),
                medicalFolder.getStatus(),
                medicalFolder.getCreatedAt(),
                medicalFolder.getUpdatedAt()
        );
    }


    public Page<ConsultationResponse> getPatientConsultations(UUID patientId, Pageable pageable)
    {
        // i need to retrieve a page of consultation from database
        Page<Consultation>  consultations =
                consultationRepository.findByMedicalFolderPatientId(
                        patientId,
                        pageable
                );

        Set<UUID> doctorIds = consultations.stream()
                .map(Consultation::getDoctorId)
                .collect(Collectors.toSet()); // instead of traverse consultations page and adding doctorId to set;




    }
}
