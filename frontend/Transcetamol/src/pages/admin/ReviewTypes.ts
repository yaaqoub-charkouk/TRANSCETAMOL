import type { FamilySummary, VerificationSummary } from "./AdminDashboardTypes";

export type FamilyStatus = FamilySummary["recentRequests"][number]["status"];
export type FamilyAction = "CREATE" | "LINK" | "REVOKE";

export interface FamilyRequest {
  id: string;
  parentId: string;
  parentFirstName: string;
  parentLastName: string;
  firstName?: string;
  lastName?: string;
  dateOfBirth?: string;
  relationship?: string;
  type: "ADD_CHILD" | "REMOVE_LINK";
  status: FamilyStatus;
  submittedAt: string;
  childId?: string;
  proofFileId?: string;
  proofFileName?: string;
  reviewerName?: string;
  reason?: string;
  decision?: FamilyAction;
  confirmLastResponsible?: boolean;
  rejectionReason?: string;
  decidedAt?: string;
  adminId?: string;
}

export interface FamilyDetail {
  request: FamilyRequest;
  currentLink: { approved: boolean; anotherResponsibleRemains: boolean } | null;
  lastResponsibleReviewRequired: boolean;
}

export interface Candidate {
  childId: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
}

export type Category =
  VerificationSummary["pendingApplications"][number]["professionalCategory"];
export interface Application {
  applicationId: string;
  doctorUserId: string;
  doctorFirstName?: string;
  doctorLastName?: string;
  specialtyName?: string;
  professionalCategory: Category;
  revision: number;
  status: string;
  assignedReviewerUserId?: string;
  submittedAt: string | null;
}

export interface Evidence {
  reviewerName?: string;
  documentId: string;
  documentType: string;
  documentNumber?: string;
  issuingAuthority?: string;
  issuingCountry?: string;
  issuedOn?: string;
  expiresOn?: string;
  fileName: string;
  reviewStatus: string;
  reviewComment?: string;
  reviewedAt?: string;
  reviewedByUserId?: string;
}

export interface ApplicationDetail {
  reviewerName?: string;
  summary: Application;
  professionalSnapshot: {
    licenceNumber?: string;
    licenseIssuingAuthority?: string;
    licenseIssuingCountry?: string;
    licenseIssuedOn?: string;
    licenseExpiresOn?: string;
  };
  applicantNote?: string;
  declarationVersion: string;
  documents: Evidence[];
  allowedActions: string[];
  finalReview?: {
    reviewerName?: string;
    decision: "APPROVE" | "REJECT" | "REQUEST_CHANGES";
    reason?: string;
    reviewedAt: string;
    reviewedByUserId: string;
  };
}

export interface ApplicationPage {
  content: Application[];
  page: number;
  size: number;
  totalPages: number;
  totalElements: number;
}

export interface DoctorStatus {
  doctorName?: string;
  status: string;
  accessSyncStatus: string;
  canUseDoctorFeatures: boolean;
  doctorAccessDesired: boolean;
  currentStatusSince: string;
  reason?: string;
  approvedApplicationId?: string;
  history: {
    reviewerName?: string;
    previousStatus?: string;
    newStatus: string;
    reason?: string;
    createdAt: string;
    actorUserId?: string;
  }[];
}
