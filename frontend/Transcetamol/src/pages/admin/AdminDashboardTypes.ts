export interface FamilySummary {
  pendingRequestsCount: number;
  recentRequests: {
    requestId: string;
    parentId?: string;
    childId?: string;
    parentName?: string;
    childName?: string;
    type: "ADD_CHILD" | "REMOVE_LINK";
    status: "PENDING" | "APPROVING" | "APPROVED" | "REJECTED";
    submittedAt: string;
  }[];
}

export interface VerificationSummary {
  submittedCount: number;
  underReviewCount: number;
  changesRequestedCount: number;
  approvedCount: number;
  rejectedCount: number;
  accessSyncFailedCount: number;
  pendingApplications: {
    doctorUserId?: string;
    doctorName?: string;
    applicationId: string;
    professionalCategory: "GENERAL_PRACTITIONER" | "SPECIALIST";
    status: "SUBMITTED";
    submittedAt: string | null;
  }[];
  recentDecisions: {
    doctorName?: string;
    applicationId: string;
    decision: "APPROVE" | "REJECT" | "REQUEST_CHANGES";
    reviewedAt: string;
  }[];
  accessSynchronizationFailures: {
    doctorName?: string;
    doctorUserId: string;
    updatedAt: string;
  }[];
}

export interface Activity {
  reviewerId?: string;
  parentId?: string;
  childId?: string;
  id: string;
  at: string;
  reviewer?: string;
  subject?: string;
  action: string;
  reason?: string;
  status?: string;
  applicationId?: string;
  doctorUserId?: string;
  fileName?: string;
}
