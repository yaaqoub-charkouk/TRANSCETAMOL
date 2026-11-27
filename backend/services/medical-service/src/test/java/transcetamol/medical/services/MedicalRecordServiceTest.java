package transcetamol.medical.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.dto.prescription.PrescriptionDetailsResponse;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.models.*;
import transcetamol.medical.repositories.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MedicalRecordServiceTest {
    private final AllergyRepository allergies = mock(AllergyRepository.class);
    private final PrescriptionRepository prescriptions = mock(PrescriptionRepository.class);
    private final TreatmentRepository treatments = mock(TreatmentRepository.class);
    private final VaccinationRepository vaccinations = mock(VaccinationRepository.class);
    private final MedicalReportRepository reports = mock(MedicalReportRepository.class);
    private final UserServiceClient users = mock(UserServiceClient.class);
    private final MedicalRecordService service = new MedicalRecordService(allergies, prescriptions,
            treatments, vaccinations, reports, new ConsultationAuthorizationService(users));
    private final UUID id = UUID.randomUUID();
    private final UUID patient = UUID.randomUUID();
    private final UUID doctor = UUID.randomUUID();

    private Prescription fixture(String category) {
        var folder = mock(MedicalFolder.class);
        when(folder.getPatientId()).thenReturn(patient);
        switch (category) {
            case "allergies" -> {
                var record = mock(Allergy.class);
                when(record.getMedicalFolder()).thenReturn(folder);
                when(allergies.findById(id)).thenReturn(Optional.of(record));
            }
            case "prescriptions" -> {
                var consultation = mock(Consultation.class);
                when(consultation.getMedicalFolder()).thenReturn(folder);
                var record = mock(Prescription.class);
                when(record.getConsultation()).thenReturn(consultation);
                when(record.getItems()).thenReturn(List.of());
                when(prescriptions.findById(id)).thenReturn(Optional.of(record));
                return record;
            }
            case "treatments" -> {
                var record = mock(Treatment.class);
                when(record.getMedicalFolder()).thenReturn(folder);
                when(treatments.findById(id)).thenReturn(Optional.of(record));
            }
            case "vaccinations" -> {
                var record = mock(Vaccination.class);
                when(record.getMedicalFolder()).thenReturn(folder);
                when(vaccinations.findById(id)).thenReturn(Optional.of(record));
            }
            case "reports" -> {
                var record = mock(MedicalReport.class);
                when(record.getMedicalFolder()).thenReturn(folder);
                when(reports.findById(id)).thenReturn(Optional.of(record));
            }
        }
        return null;
    }

    private Object read(String category, UUID caller, Role role) {
        return switch (category) {
            case "allergies" -> service.getAllergy(id, caller, role);
            case "prescriptions" -> service.getPrescription(id, caller, role);
            case "treatments" -> service.getTreatment(id, caller, role);
            case "vaccinations" -> service.getVaccination(id, caller, role);
            case "reports" -> service.getMedicalReport(id, caller, role);
            default -> throw new IllegalArgumentException(category);
        };
    }

    @ParameterizedTest
    @ValueSource(strings = {"allergies", "prescriptions", "treatments", "vaccinations", "reports"})
    void patientMayReadOnlyOwnRecord(String category) {
        fixture(category);
        assertNotNull(read(category, patient, Role.PATIENT));
        assertThrows(AccessDeniedException.class, () -> read(category, UUID.randomUUID(), Role.PATIENT));
        verifyNoInteractions(users);
    }

    @ParameterizedTest
    @ValueSource(strings = {"allergies", "prescriptions", "treatments", "vaccinations", "reports"})
    void doctorRequiresActiveRelationshipWithActualOwner(String category) {
        fixture(category);
        when(users.hasActiveDoctorPatientRelationship(doctor, patient)).thenReturn(true);
        assertNotNull(read(category, doctor, Role.DOCTOR));
        when(users.hasActiveDoctorPatientRelationship(doctor, patient)).thenReturn(false);
        assertThrows(AccessDeniedException.class, () -> read(category, doctor, Role.DOCTOR));
        verify(users, times(2)).hasActiveDoctorPatientRelationship(doctor, patient);
    }

    @ParameterizedTest
    @ValueSource(strings = {"allergies", "prescriptions", "treatments", "vaccinations", "reports"})
    void unsupportedOrMissingIdentityIsDeniedBeforeLookup(String category) {
        for (Role role : new Role[]{Role.ADMIN, Role.SECRETARY, Role.RESPONSIBLE, null}) {
            assertThrows(AccessDeniedException.class, () -> read(category, patient, role));
        }
        assertThrows(AccessDeniedException.class, () -> read(category, null, Role.PATIENT));
        verifyNoInteractions(allergies, prescriptions, treatments, vaccinations, reports, users);
    }

    @ParameterizedTest
    @ValueSource(strings = {"allergies", "prescriptions", "treatments", "vaccinations", "reports"})
    void missingRecordReturnsNotFound(String category) {
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> read(category, patient, Role.PATIENT)).getStatusCode().value());
    }

    @Test
    void prescriptionIncludesItemsAfterAuthorization() {
        var record = fixture("prescriptions");
        var item = mock(PrescriptionItem.class);
        UUID itemId = UUID.randomUUID();
        when(item.getId()).thenReturn(itemId);
        when(item.getLabel()).thenReturn("Example item");
        when(record.getItems()).thenReturn(List.of(item));
        var response = (PrescriptionDetailsResponse) read("prescriptions", patient, Role.PATIENT);
        assertEquals(itemId, response.getItems().getFirst().getId());
        assertEquals("Example item", response.getItems().getFirst().getLabel());
        clearInvocations(record);
        assertThrows(AccessDeniedException.class, () -> read("prescriptions", doctor, Role.DOCTOR));
        verify(record, never()).getItems();
    }
}
