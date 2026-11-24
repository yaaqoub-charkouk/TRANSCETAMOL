export interface DoctorIdentity {
  firstName: string;
  lastName: string;
  profilePictureId: string | null;
}

export interface DoctorSummaryResponse extends DoctorIdentity {
  id: string;
  specialty: string;
}

export interface PrescriptionResponse {
  id: string;
  consultationId: string;
  doctor: DoctorSummaryResponse;
  status: "DRAFT" | "FINAL" | "CANCELLED";
  generalInstructions: string | null;
  validUntil: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ConsultationResponse {
  id: string;
  doctor: DoctorSummaryResponse;
  status: "OPEN" | "CLOSED";
  mode: "ONLINE" | "IN_PERSON";
  chiefComplaint: string | null;
  startedAt: string;
  closedAt: string | null;
}

export interface ClinicalAssessmentResponse {
  id: string;
  subjectiveNotes: string | null;
  objectiveFindings: string | null;
  assessmentSummary: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface DiagnosisResponse {
  id: string;
  code: string | null;
  label: string;
  description: string | null;
  status: "SUSPECTED" | "CONFIRMED" | "RULED_OUT";
  severity: "MILD" | "MODERATE" | "SEVERE" | null;
  primary: boolean;
  createdAt: string;
}

export interface PrescriptionItemResponse {
  id: string;
  type:
    | "MEDICATION"
    | "LAB_TEST"
    | "IMAGING"
    | "DIET"
    | "PHYSIOTHERAPY"
    | "LIFESTYLE"
    | "REFERRAL";
  label: string;
  details: string | null;
  dosage: string | null;
  dosageUnit: string | null;
  frequency: string | null;
  duration: string | null;
  route: string | null;
  quantity: number | null;
  instructions: string | null;
  priority: number | null;
  createdAt: string;
}

export interface PrescriptionDetailsResponse extends Omit<
  PrescriptionResponse,
  "consultationId" | "doctor"
> {
  items: PrescriptionItemResponse[];
}

export interface ConsultationDetailsResponse extends ConsultationResponse {
  patient: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    profilePictureId: string | null;
  };
  clinicalAssessment: ClinicalAssessmentResponse | null;
  diagnoses: DiagnosisResponse[];
  prescription: PrescriptionDetailsResponse | null;
  doctorNote: {
    id: string;
    content: string;
    createdAt: string;
    updatedAt: string;
  } | null;
}

export interface AllergyResponse {
  id: string;
  allergen: string;
  allergyType: "FOOD" | "MEDICATION" | "ENVIRONMENTAL" | "OTHER";
  reaction: string | null;
  severity: "MILD" | "MODERATE" | "SEVERE";
  clinicalStatus: "ACTIVE" | "RESOLVED";
  verificationStatus: "SUSPECTED" | "CONFIRMED";
  discoveredAt: string | null;
  notes: string | null;
}

export type AllergyOverviewResponse = Pick<AllergyResponse, "id" | "allergen" | "severity">;
