# Medical retrieval contract

All context calls forward the caller bearer token. Doctor routes use the patient user UUID, and the medical service checks the active doctor-patient relationship before reading records.

| Category | Medical context path suffix | Response | Supported scopes | Latest ordering |
|---|---|---|---|---|
| ALLERGIES | allergies | List<AllergyResponse> | RELEVANT, ACTIVE, LATEST | createdAt DESC, id DESC |
| CONSULTATIONS | consultations | List<ConsultationResponse>, enriched through GET /api/medical/consultations/{id} | RELEVANT, ACTIVE (OPEN), LATEST | startedAt DESC, id DESC |
| PRESCRIPTIONS | prescriptions | List<PrescriptionResponse>, enriched with prescription details/items through the consultation endpoint | RELEVANT, LATEST | createdAt DESC, id DESC |
| TREATMENTS | treatments | List<TreatmentResponse> | RELEVANT, ACTIVE, LATEST | createdAt DESC, id DESC |
| VACCINATIONS | vaccinations | List<VaccinationResponse> | RELEVANT, LATEST | createdAt DESC, id DESC |
| REPORTS | reports | List<MedicalReportResponse> (metadata only) | RELEVANT, LATEST | createdAt DESC, id DESC |
| OVERVIEW | folder and overview | MedicalOverviewContext | RELEVANT | Current partial summary |

Path prefixes: `/api/medical/context/me/` and `/api/medical/context/patients/{patientId}/`.

List endpoints accept optional positive `limit`. Allergy, consultation, and treatment endpoints also accept their medical `status` enum. Missing limit retrieves all matching rows; LATEST sends limit=1. RELEVANT currently fetches all records in that category, not semantic ranking. No file contents are downloaded or parsed.

Overview combines folder metadata with the existing dashboard summary: top-three active allergies and treatments, counts, next vaccination, and latest consultation. It is explicitly labeled incomplete. Use the individual categories for complete record lists.

Unsupported category/scope combinations fail instead of silently returning another scope. Detail-fetch failures abort generation rather than masquerading as empty records. The current SSE controller converts these failures to an error event.

## Classification prompt alignment

Keep AI_CLASSIFICATION_PROMPT consistent with the table. OVERVIEW is only RELEVANT. Ask clarification for unspecified record categories (for example, `show my latest record`) and undefined active prescriptions/vaccinations/reports. Do not treat FINAL prescriptions as active medications: validity and actual use are different concepts. Consultation questions can retrieve assessments, diagnoses, notes, and prescription items; report questions can use only stored metadata.

## Verification

AI targeted tests: `./mvnw -Dtest=MedicalContextServiceTest,MedicalServiceClientTest test`
Medical targeted tests: `./mvnw -Dtest=MedicalContextControllerTest test`

Live checks after rebuilding both services: patient and authorized doctor for each category; deny an unrelated doctor; empty lists; latest ordering; active filtering; prescription medication items; report metadata limitations. Mock-based tests do not verify the real database or Gemini responses.

All-record retrieval and per-consultation detail enrichment can be expensive on large folders. Context budgets and batching remain follow-up work; do not silently truncate and present incomplete context as exhaustive.
