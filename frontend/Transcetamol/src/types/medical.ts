import type { ConsultationMode, Gender } from ".";

export interface DoctorIdentity {
  firstName: string;
  lastName: string;
  profilePictureId: string | null;
}

export interface DoctorSummaryResponse extends DoctorIdentity {
  id: string;
  specialty: string;
}

export interface DoctorPublicResponse extends DoctorIdentity {
  id: string;
  userId: string;
  specialtyName: string;
  yearsExperience: number;
  biography: string;
  officeAddress: string;
  consultationMode: ConsultationMode;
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

export type AllergyOverviewResponse = Pick<
  AllergyResponse,
  "id" | "allergen" | "severity"
>;

export interface VaccinationResponse {
  id: string;
  vaccineName: string;
  doseNumber: number | null;
  administrationDate: string | null;
  nextDueDate: string | null;
  status: "SCHEDULED" | "GIVEN" | "COMPLETED" | "OVERDUE";
  notes: string | null;
}

export type VaccinationOverviewResponse = Pick<
  VaccinationResponse,
  "id" | "vaccineName" | "nextDueDate"
>;

export interface MedicalReportResponse {
  id: string;
  originalFileName: string;
  contentType: string;
  documentType: "LAB_RESULT" | "IMAGING" | "CLINICAL_NOTE" | "OTHER";
  title: string;
  description: string | null;
  fileId: string;
  createdAt: string;
}

export interface TreatmentResponse {
  id: string;
  title: string;
  description: string | null;
  status: "ACTIVE" | "PAUSED" | "COMPLETED" | "CANCELLED";
  currentInstructions: string | null;
  diagnosisId: string | null;
  diagnosisLabel: string | null;
  startDate: string;
  endDate: string | null;
  createdAt: string;
  updatedAt: string;
}

export type TreatmentOverviewResponse = Pick<
  TreatmentResponse,
  "id" | "title" | "status" | "startDate" | "currentInstructions"
>;

// Patient medical folder Overview
export interface PatientMedicalFolderResponse {
  id: string;
  patientId: string;
  bloodType: "A" | "B" | "AB" | "O" | null;
  rhFactor: "POSITIVE" | "NEGATIVE" | null;
  status: "ACTIVE" | "ARCHIVED";
  createdAt: string;
  updatedAt: string;
}

export interface MedicalFolderOverviewResponse {
  activeTreatmentsCount: number;
  activeAllergiesCount: number;
  activeTreatments: TreatmentOverviewResponse[];
  activeAllergies: AllergyOverviewResponse[];
  nextVaccination: VaccinationOverviewResponse | null;
  latestConsultation: ConsultationResponse | null;
}

export const DoctorPatientStatus = {
  ACTIVE: "ACTIVE",
  REFERRED: "REFERRED",
  ENDED: "ENDED",
} as const;

type DoctorPatientStatus =
  (typeof DoctorPatientStatus)[keyof typeof DoctorPatientStatus];

// My Doctors

export interface MyDoctorsResponse {
  doctor: DoctorPublicResponse;
  primaryDoctor: boolean;
  status: DoctorPatientStatus;
  assignedAt: string;
}

export interface FriendResponse extends DoctorIdentity {
  userId: string;
  friendshipStatus: "PENDING" | "ACCEPTED";
}

// Doctor Chat

export interface ChatParticipant extends DoctorIdentity {
  userId: string;
  role: "DOCTOR" | "PATIENT";
  joinedAt: string;
}

export interface ChatMessage {
  id: string;
  conversationId: string;
  senderId: string | null;
  senderType: "USER" | "AI";
  content: string;
  createdAt: string;
  readAt: string | null;
}

export interface DoctorChatConversation {
  id: string;
  type: "DOCTOR_PATIENT";
  participants: ChatParticipant[];
  createdAt: string;
  updatedAt: string;
  lastMessage: ChatMessage | null;
  totalUnreadMessages: number;
}

export interface DoctorChatListResponse {
  conversations: DoctorChatConversation[];
  totalUnreadMessages: number;
}

export interface ChatReadResponse {
  updatedMessages: number;
  readAt: string;
}

export interface ChatReadReceipt {
  conversationId: string;
  readerId: string;
  messageIds: string[];
  readAt: string;
}

export interface ChatContactResponse extends DoctorIdentity {
  userId: string;
  relationship: "CARE_TEAM" | "FRIEND";
}

// Ai Chat

export type AiSourceCategory =
  | "ALLERGIES"
  | "CONSULTATIONS"
  | "PRESCRIPTIONS"
  | "TREATMENTS"
  | "VACCINATIONS"
  | "REPORTS"
  | "OVERVIEW";

export interface AiSource {
  category: AiSourceCategory;
  id: string;
  label: string;
}

export interface AiStreamEvent {
  type: "chunk" | "sources" | "done" | "error";
  text?: string;
  code?: string;
}

export interface AiChatConversation extends Omit<
  DoctorChatConversation,
  "type"
> {
  type: "AI_CHAT";
}

export interface DoctorPatientResponse {
  doctorId: string;
  patientId: string;
  patientFirstName: string;
  patientLastName: string;
  patientProfilePictureId: string | null;
  patientAge: number | null;
  patientGender: Gender | null;
  primaryDoctor: boolean;
  status: DoctorPatientStatus;
  assignedAt: string;
}
