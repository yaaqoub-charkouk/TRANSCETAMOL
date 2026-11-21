package transcetamol.aiservice.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import transcetamol.aiservice.dto.external.medical_service.allergy.AllergyResponse;

import transcetamol.aiservice.dto.external.medical_service.consultation.ConsultationResponse;
import transcetamol.aiservice.dto.external.medical_service.prescription.PrescriptionResponse;
import transcetamol.aiservice.dto.external.medical_service.treatment.TreatmentResponse;
import transcetamol.aiservice.dto.external.medical_service.vaccination.VaccinationResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalReport.MedicalReportResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalFolder.PatientMedicalFolderResponse;
import transcetamol.aiservice.dto.external.medical_service.medicalFolder.MedicalFolderOverviewResponse;
import transcetamol.aiservice.enums.external.medical_service.ConsultationStatus;
import transcetamol.aiservice.enums.external.medical_service.TreatmentStatus;
import transcetamol.aiservice.dto.external.medical_service.consultation.ConsultationDetailsResponse;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;
import transcetamol.aiservice.enums.external.medical_service.AllergyClinicalStatus;


@HttpExchange
public interface MedicalServiceClient {

    @GetExchange("/api/medical/context/me/allergies")
    List<AllergyResponse> getMyAllergies(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "status", required = false)
            AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false)
            Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/allergies")
    List<AllergyResponse> getPatientAllergies(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false)
            AllergyClinicalStatus status,
            @RequestParam(name = "limit", required = false)
            Integer limit
    );

    @GetExchange("/api/medical/context/me/consultations")
    List<ConsultationResponse> getMyConsultations(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "status", required = false) ConsultationStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/consultations")
    List<ConsultationResponse> getPatientConsultations(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false) ConsultationStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/me/prescriptions")
    List<PrescriptionResponse> getMyPrescriptions(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/prescriptions")
    List<PrescriptionResponse> getPatientPrescriptions(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/me/treatments")
    List<TreatmentResponse> getMyTreatments(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "status", required = false) TreatmentStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/treatments")
    List<TreatmentResponse> getPatientTreatments(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "status", required = false) TreatmentStatus status,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/me/vaccinations")
    List<VaccinationResponse> getMyVaccinations(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/vaccinations")
    List<VaccinationResponse> getPatientVaccinations(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/me/reports")
    List<MedicalReportResponse> getMyReports(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/patients/{patientId}/reports")
    List<MedicalReportResponse> getPatientReports(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId,
            @RequestParam(name = "limit", required = false) Integer limit
    );

    @GetExchange("/api/medical/context/me/folder")
    PatientMedicalFolderResponse getMyMedicalFolder(
            @RequestHeader("Authorization") String authorization
    );

    @GetExchange("/api/medical/context/patients/{patientId}/folder")
    PatientMedicalFolderResponse getPatientMedicalFolder(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId
    );

    @GetExchange("/api/medical/context/me/overview")
    MedicalFolderOverviewResponse getMyOverview(
            @RequestHeader("Authorization") String authorization
    );

    @GetExchange("/api/medical/context/patients/{patientId}/overview")
    MedicalFolderOverviewResponse getPatientOverview(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("patientId") UUID patientId
    );

    @GetExchange("/api/medical/consultations/{consultationId}")
    ConsultationDetailsResponse getConsultationDetails(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("consultationId") UUID consultationId
    );
}