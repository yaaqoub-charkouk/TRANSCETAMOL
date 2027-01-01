export type DoctorVerificationStatus =
  | "NOT_SUBMITTED"
  | "PENDING"
  | "VERIFIED"
  | "REJECTED"
  | "SUSPENDED"
  | "REVOKED";

export type DoctorAccessSyncStatus =
  "NOT_REQUIRED" | "PENDING" | "SYNCED" | "FAILED";

export type ProfessionalCategory = "GENERAL_PRACTITIONER" | "SPECIALIST";

export type VerificationApplicationStatus =
  | "DRAFT"
  | "SUBMITTED"
  | "UNDER_REVIEW"
  | "CHANGES_REQUESTED"
  | "APPROVED"
  | "REJECTED"
  | "WITHDRAWN";

export type VerificationDocumentType =
  | "IDENTITY_DOCUMENT"
  | "MEDICAL_DEGREE"
  | "MEDICAL_LICENSE"
  | "SPECIALTY_CERTIFICATE"
  | "PROFESSIONAL_CARD"
  | "ADDITIONAL_DIPLOMA"
  | "OTHER";

export type DocumentReviewStatus = "PENDING" | "ACCEPTED" | "REJECTED";

export type ApplicantAction =
  | "CREATE_APPLICATION"
  | "EDIT_DRAFT"
  | "ADD_DOCUMENT"
  | "REMOVE_DOCUMENT"
  | "SUBMIT"
  | "WITHDRAW";

export interface MyDoctorVerificationResponse {
  doctorUserId: string;
  verificationStatus: DoctorVerificationStatus;
  accessSyncStatus: DoctorAccessSyncStatus;
  canUseDoctorFeatures: boolean;
  reason?: string | null;
  currentStatusSince?: string | null;
  openCaseId: string | null;
  currentApplicationId: string | null;
  currentApplicationStatus: VerificationApplicationStatus | null;
  missingDocumentTypes: VerificationDocumentType[];
  allowedActions: ApplicantAction[];
}

export interface ApplicantDoctorProfile {
  id: string;
  userId: string;
  specialtyId: string | null;
  specialtyName: string | null;
  licenseNumber: string | null;
}

export interface VerificationApplicationSummary {
  applicationId: string;
  caseId: string;
  revision: number;
  status: VerificationApplicationStatus;
  doctorUserId: string;
  doctorFirstName: string | null;
  doctorLastName: string | null;
  professionalCategory: ProfessionalCategory;
  specialtyName: string | null;
  assignedReviewerUserId: string | null;
  submittedAt: string | null;
  decidedAt: string | null;
}

export interface VerificationApplicationPage {
  content: VerificationApplicationSummary[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface VerificationDocument {
  documentId: string;
  fileId: string;
  documentType: VerificationDocumentType;
  documentNumber: string | null;
  issuingAuthority: string | null;
  issuingCountry: string | null;
  issuedOn: string | null;
  expiresOn: string | null;
  fileName: string | null;
  mimeType: string | null;
  size: number | null;
  checksum: string | null;
  reviewStatus: DocumentReviewStatus;
  reviewComment: string | null;
  reviewedByUserId: string | null;
  reviewerName: string | null;
  reviewedAt: string | null;
}

export interface ProfessionalSnapshot {
  licenceNumber: string | null;
  licenseIssuingAuthority: string | null;
  licenseIssuingCountry: string | null;
  licenseIssuedOn: string | null;
  licenseExpiresOn: string | null;
}

export interface ReviewSnapshot {
  decision: string;
  reason: string | null;
  reviewedByUserId: string | null;
  reviewerName: string | null;
  reviewedAt: string | null;
}

export interface VerificationApplicationDetail {
  summary: VerificationApplicationSummary;
  specialistFrom: string | null;
  professionalSnapshot: ProfessionalSnapshot;
  applicantNote: string | null;
  reviewerName: string | null;
  documents: VerificationDocument[];
  finalReview: ReviewSnapshot | null;
  allowedActions: ApplicantAction[];
  declarationVersion: string | null;
}

export interface CreateVerificationApplicationPayload {
  professionalCategory: ProfessionalCategory;
  licenseIssuingAuthority: string;
  licenseIssuingCountry: string;
  licenseIssuedOn: string;
  licenseExpiresOn?: string | null;
  applicantNote?: string | null;
}

export interface UpdateVerificationApplicationPayload {
  professionalCategory?: ProfessionalCategory;
  licenseIssuingAuthority?: string;
  licenseIssuingCountry?: string;
  licenseIssuedOn?: string;
  licenseExpiresOn?: string | null;
  applicantNote?: string | null;
}

export interface UploadVerificationDocumentInput {
  applicationId: string;
  file: File;
  documentType: VerificationDocumentType;
  documentNumber?: string | null;
  issuingAuthority?: string | null;
  issuingCountry?: string | null;
  issuedOn?: string | null;
  expiresOn?: string | null;
  onUploadProgress?: (percent: number) => void;
}

export interface RemoveVerificationDocumentInput {
  applicationId: string;
  documentId: string;
}

export interface SubmitVerificationInput {
  applicationId: string;
  declarationAccepted: true;
}

export interface WithdrawVerificationInput {
  applicationId: string;
  reason?: string;
}

export const DOCUMENT_TYPE_LABELS: Record<VerificationDocumentType, string> = {
  IDENTITY_DOCUMENT: "Identity document",
  MEDICAL_DEGREE: "Medical degree",
  MEDICAL_LICENSE: "Medical license",
  SPECIALTY_CERTIFICATE: "Specialty certificate",
  PROFESSIONAL_CARD: "Professional card",
  ADDITIONAL_DIPLOMA: "Additional diploma",
  OTHER: "Other supporting document",
};

export const ALLOWED_VERIFICATION_MIME_TYPES = [
  "application/pdf",
  "image/jpeg",
  "image/png",
] as const;

export const MAX_VERIFICATION_DOCUMENTS = 20;

export function getRequiredDocumentTypes(
  category: ProfessionalCategory,
): VerificationDocumentType[] {
  if (category === "SPECIALIST") {
    return [
      "IDENTITY_DOCUMENT",
      "MEDICAL_DEGREE",
      "MEDICAL_LICENSE",
      "SPECIALTY_CERTIFICATE",
    ];
  }
  return ["IDENTITY_DOCUMENT", "MEDICAL_DEGREE", "MEDICAL_LICENSE"];
}

export function getFileCategoryForDocumentType(
  documentType: VerificationDocumentType,
): "IDENTIFICATION" | "OTHER" {
  return documentType === "IDENTITY_DOCUMENT" ? "IDENTIFICATION" : "OTHER";
}
