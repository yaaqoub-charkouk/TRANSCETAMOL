import type {
  AllergyResponse,
  ConsultationResponse,
  DiagnosisResponse,
  PrescriptionItemResponse,
  PrescriptionResponse,
} from "./medical";

// Clinical notes & assessment

export interface UpdateChiefComplaintPayload {
  chiefComplaint: string;
}

export interface UpdateChiefComplaintResponse {
  consultationId: string;
  chiefComplaint: string;
  updatedAt: string;
}

export interface ClinicalAssessmentPayload {
  subjectiveNotes: string;
  objectiveFindings: string;
  assessmentSummary: string;
}

export interface DoctorNotePayload {
  content: string;
}

export interface DoctorNoteResponse {
  id: string;
  content: string;
  createdAt: string;
  updatedAt: string;
}

// Diagnoses

export interface CreateDiagnosisPayload {
  code?: string | null;
  label: string;
  description?: string | null;
  status: DiagnosisResponse["status"];
  severity?: DiagnosisResponse["severity"];
  primary: boolean;
}

export interface UpdateDiagnosisPayload {
  code?: string | null;
  label?: string;
  description?: string | null;
  status?: DiagnosisResponse["status"];
  severity?: DiagnosisResponse["severity"];
  primary?: boolean;
}

// Prescription & items

export interface CreatePrescriptionPayload {
  generalInstructions?: string | null;
  validUntil?: string | null;
}

export interface UpdatePrescriptionPayload {
  generalInstructions?: string | null;
  validUntil?: string | null;
}

export interface CreatePrescriptionResponse {
  id: string;
  status: PrescriptionResponse["status"];
  generalInstructions: string | null;
  validUntil: string | null;
  createdAt: string;
}

export interface CreatePrescriptionItemPayload {
  type: PrescriptionItemResponse["type"];
  label: string;
  details?: string | null;
  dosage?: string | null;
  dosageUnit?: string | null;
  frequency?: string | null;
  duration?: string | null;
  route?: string | null;
  quantity?: number | null;
  instructions?: string | null;
  priority?: number | null;
}

export type UpdatePrescriptionItemPayload =
  Partial<CreatePrescriptionItemPayload>;

// Allergies

export interface CreateAllergyPayload {
  allergen: string;
  allergyType: AllergyResponse["allergyType"];
  reaction: string;
  severity: AllergyResponse["severity"];
  clinicalStatus: AllergyResponse["clinicalStatus"];
  verificationStatus: AllergyResponse["verificationStatus"];
  discoveredAt?: string | null;
  notes?: string | null;
}

// Doctor consultation listing

export interface DoctorConsultationPatient {
  id: string;
  firstName: string | null;
  lastName: string | null;
  profilePictureId: string | null;
}

export interface DoctorConsultationItem {
  id: string;
  patient: DoctorConsultationPatient;
  status: ConsultationResponse["status"];
  mode: ConsultationResponse["mode"];
  startedAt: string;
  closedAt: string | null;
}

export interface DoctorConsultationsParams {
  search?: string;
  status?: ConsultationResponse["status"];
  mode?: ConsultationResponse["mode"];
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}
