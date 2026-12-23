package transcetamol.medical.services;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import transcetamol.medical.authorization.ConsultationAuthorizationService;
import transcetamol.medical.clients.UserServiceClient;
import transcetamol.medical.controllers.ConsultationController;
import transcetamol.medical.controllers.PatientMedicalFolderController;
import transcetamol.medical.controllers.internal.MedicalContextController;
import transcetamol.medical.dto.consultation.StartConsultationRequest;
import transcetamol.medical.dto.consultation.UpdateChiefComplaintRequest;
import transcetamol.medical.dto.external.user_service.DoctorPublicResponse;
import transcetamol.medical.enums.ConsultationMode;
import transcetamol.medical.enums.ConsultationStatus;
import transcetamol.medical.enums.PrescriptionStatus;
import transcetamol.medical.enums.external.auth_service.Role;
import transcetamol.medical.models.Consultation;
import transcetamol.medical.models.MedicalFolder;
import transcetamol.medical.models.Prescription;
import transcetamol.medical.security.JwtRoleExtractor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(showSql = false)
@Import({ConsultationService.class, ConsultationAuthorizationService.class,
        MedicalFolderService.class, MedicalRecordService.class})
class ConsultationVisibilityTest {

    @Autowired EntityManager entityManager;
    @Autowired ConsultationService consultations;
    @Autowired ConsultationAuthorizationService authorization;
    @Autowired MedicalFolderService folders;
    @Autowired MedicalRecordService records;
    @MockitoBean UserServiceClient users;

    private final UUID patient = UUID.randomUUID();
    private final UUID doctor = UUID.randomUUID();
    private final UUID other = UUID.randomUUID();
    private final MedicalFolder folder = new MedicalFolder();
    private final JwtRoleExtractor roles = new JwtRoleExtractor();

    @BeforeEach
    void setup() {
        folder.setPatientId(patient);
        entityManager.persist(folder);
        when(users.hasActiveDoctorPatientRelationship(doctor, patient)).thenReturn(true);
        when(users.hasActiveDoctorPatientRelationship(other, patient)).thenReturn(true);
        when(users.getDoctorPublic(doctor)).thenReturn(mock(DoctorPublicResponse.class));
    }

    private Jwt token(UUID id, Role role) {
        return Jwt.withTokenValue("doctor-token").header("alg", "RS256")
                .subject(id.toString())
                .claim("realm_access", Map.of("roles", List.of(role.name())))
                .build();
    }

    private Prescription visit(ConsultationStatus status, PrescriptionStatus prescriptionStatus) {
        LocalDateTime now = LocalDateTime.now();
        Consultation consultation = new Consultation();
        consultation.setDoctorId(doctor);
        consultation.setMedicalFolder(folder);
        consultation.setStatus(status);
        consultation.setMode(ConsultationMode.IN_PERSON);
        consultation.setStartedAt(status == ConsultationStatus.OPEN ? now : now.minusDays(1));
        consultation.setCreatedAt(now);
        consultation.setUpdatedAt(now);
        entityManager.persist(consultation);

        Prescription prescription = new Prescription();
        prescription.setConsultation(consultation);
        prescription.setDoctorId(doctor);
        prescription.setStatus(prescriptionStatus);
        entityManager.persist(prescription);
        return prescription;
    }

    @Test
    void startUsesAuthenticatedDoctorForAssignment() {
        var request = new StartConsultationRequest();
        request.setPatientId(patient);
        request.setMode(ConsultationMode.ONLINE);
        var controller = new ConsultationController(consultations, roles);
        var result = controller.startConsultation(request, token(doctor, Role.DOCTOR)).getBody();

        assertEquals(doctor, entityManager.find(Consultation.class, result.getId()).getDoctorId());
        verify(users).assignPatientToDoctor("Bearer doctor-token", patient);
    }

    @Test
    void onlyOwnerCanReadAndModifyOpenVisit() {
        var prescription = visit(ConsultationStatus.OPEN, PrescriptionStatus.DRAFT);
        UUID id = prescription.getConsultation().getId();
        entityManager.flush();
        entityManager.clear();

        assertThrows(AccessDeniedException.class, () -> consultations.getConsultationDetails(id, patient, Role.PATIENT));
        assertThrows(AccessDeniedException.class, () -> consultations.getConsultationDetails(id, other, Role.DOCTOR));
        assertThrows(AccessDeniedException.class, () -> records.getPrescription(prescription.getId(), patient, Role.PATIENT));
        assertThrows(AccessDeniedException.class, () -> records.getPrescription(prescription.getId(), other, Role.DOCTOR));
        assertNotNull(consultations.getConsultationDetails(id, doctor, Role.DOCTOR).getPrescription());

        var request = new UpdateChiefComplaintRequest();
        request.setChiefComplaint("Updated");
        assertThrows(AccessDeniedException.class, () -> consultations.updateChiefComplaint(id, request, other, Role.DOCTOR));
        consultations.updateChiefComplaint(id, request, doctor, Role.DOCTOR);
        assertEquals("Updated", consultations.getConsultationDetails(id, doctor, Role.DOCTOR).getChiefComplaint());
    }

    @Test
    void closedVisitRemainsReadableWithoutExposingDraft() {
        var draft = visit(ConsultationStatus.CLOSED, PrescriptionStatus.DRAFT);
        UUID id = draft.getConsultation().getId();
        entityManager.flush();
        entityManager.clear();

        assertNull(consultations.getConsultationDetails(id, patient, Role.PATIENT).getPrescription());
        assertNull(consultations.getConsultationDetails(id, other, Role.DOCTOR).getPrescription());
        assertThrows(AccessDeniedException.class, () -> records.getPrescription(draft.getId(), patient, Role.PATIENT));
        assertTrue(folders.getPatientPrescriptions(patient, PageRequest.of(0, 1)).isEmpty());
    }

    @Test
    void historyAndOverviewFilterBeforePaginationForPatientsAndParents() {
        var closed = visit(ConsultationStatus.CLOSED, PrescriptionStatus.FINAL);
        var open = visit(ConsultationStatus.OPEN, PrescriptionStatus.FINAL);
        var page = PageRequest.of(0, 1, Sort.by("startedAt").descending());
        UUID closedId = closed.getConsultation().getId();
        UUID openId = open.getConsultation().getId();
        var history = folders.getPatientConsultations(patient, null, page);
        assertEquals(1, history.getTotalElements());
        assertEquals(1, folders.getPatientConsultations(patient, null, page.next()).getTotalElements());
        assertEquals(closedId, history.getContent().getFirst().getId());
        assertEquals(closedId, folders.getPatientMedicalFolderOverview(patient).getLatestConsultation().getId());
        assertThrows(AccessDeniedException.class, () -> records.getPrescription(open.getId(), patient, Role.PATIENT));

        UUID parentId = UUID.randomUUID();
        when(users.isApprovedParent(parentId, patient)).thenReturn(true);
        var parent = token(parentId, Role.PATIENT);
        var controller = new PatientMedicalFolderController(folders, authorization, roles);
        assertEquals(1, controller.getPatientConsultations(patient, parent, page).getTotalElements());
        assertEquals(closedId, controller.getPatientOverview(patient, parent).getLatestConsultation().getId());
        var prescriptions = controller.getPatientPrescriptions(patient, parent, PageRequest.of(0, 1));
        assertEquals(1, prescriptions.getTotalElements());
        assertEquals(closed.getId(), prescriptions.getContent().getFirst().getId());

        var context = new MedicalContextController(folders, authorization, roles);
        assertTrue(context.getMyConsultations(token(patient, Role.PATIENT), ConsultationStatus.OPEN, 1).isEmpty());
        assertTrue(context.getPatientConsultations(token(other, Role.DOCTOR), patient, ConsultationStatus.OPEN, 1).isEmpty());
        assertEquals(openId, context.getPatientConsultations(token(doctor, Role.DOCTOR), patient,
                ConsultationStatus.OPEN, 1).getFirst().getId());
        assertEquals(openId, context.getPatientOverview(token(doctor, Role.DOCTOR), patient).getLatestConsultation().getId());
    }
}
