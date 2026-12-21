export type FamilyRelationship = "FATHER" | "MOTHER" | "GUARDIAN";

export type ResponsibleRelationship =
  | FamilyRelationship
  | "SPOUSE"
  | "SIBLING"
  | "CHILD"
  | "OTHER";

export type FamilyRequestType = "ADD_CHILD" | "REMOVE_LINK";

export type FamilyRequestStatus =
  | "PENDING"
  | "APPROVING"
  | "APPROVED"
  | "REJECTED";

export type FamilyRequestAction = "CREATE" | "LINK" | "REVOKE";

export interface ResponsibleChild {
  responsibleId: string;
  patientId: string;
  patientFirstName: string | null;
  patientLastName: string | null;
  relationship: ResponsibleRelationship;
  assignedAt: string;
}

export interface FamilyRequest {
  id: string;
  parentId: string;
  parentFirstName: string | null;
  parentLastName: string | null;
  type: FamilyRequestType;
  status: FamilyRequestStatus;
  firstName: string | null;
  lastName: string | null;
  dateOfBirth: string | null;
  relationship: FamilyRelationship | null;
  proofFileId: string | null;
  childId: string | null;
  reason: string | null;
  submittedAt: string;
  confirmLastResponsible: boolean;
  adminId: string | null;
  decidedAt: string | null;
  decision: FamilyRequestAction | null;
  rejectionReason: string | null;
}

export interface SubmitAddChildPayload {
  type: "ADD_CHILD";
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  relationship: FamilyRelationship;
  proofFileId: string;
}

export interface SubmitRemoveLinkPayload {
  type: "REMOVE_LINK";
  childId: string;
  reason: string;
}

export type SubmitFamilyRequestPayload =
  | SubmitAddChildPayload
  | SubmitRemoveLinkPayload;

export interface FamilyRequestCreated {
  requestId: string;
  status: FamilyRequestStatus;
}

export interface FileUploadResponse {
  id: string;
  originalFilename: string;
  mimeType: string;
  size: number;
}
