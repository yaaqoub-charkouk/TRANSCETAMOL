import { formatFullName } from "../utils/formatDisplay";

export type DoctorSecretaryStatus = "ACTIVE" | "ENDED";

export interface DoctorSecretaryAssignment {
  doctorId: string;
  secretaryId: string;
  secretaryFirstname: string | null;
  secretaryLastname: string | null;
  status: DoctorSecretaryStatus;
  assignedAt: string;
}

export interface SecretarySearchResult {
  id: string;
  firstName: string | null;
  lastName: string | null;
  email: string;
  profilePictureId?: string | null;
}

export function formatSecretaryName(
  firstName: string | null | undefined,
  lastName: string | null | undefined,
): string {
  return formatFullName(firstName, lastName, "Unnamed secretary");
}

export function sortSecretaryAssignments(
  assignments: DoctorSecretaryAssignment[],
): DoctorSecretaryAssignment[] {
  return [...assignments].sort((a, b) => {
    if (a.status !== b.status) {
      return a.status === "ACTIVE" ? -1 : 1;
    }
    return b.assignedAt.localeCompare(a.assignedAt);
  });
}
