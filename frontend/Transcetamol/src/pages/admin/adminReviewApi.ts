import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../../context/AuthContext";
import { ApiError, secureFetch } from "../../services/api";
import { ROLES } from "../../types";
import { formatFullName } from "../../utils/formatDisplay";
import type { Application } from "./ReviewTypes";

export const familyPath = "/administration/family/admin/requests";
export const verificationPath = "/doctor-verifications/admin";

export function useReview<T>(path: string, enabled = true) {
  const { isAuthenticated, role, user } = useAuth();
  return useQuery<T>({
    queryKey: ["admin-review", user?.id, path],
    queryFn: ({ signal }): Promise<T> => secureFetch(path, { signal }),
    enabled:
      enabled && isAuthenticated && role === ROLES.ADMIN && Boolean(user?.id),
    staleTime: 0,
    gcTime: 0,
  });
}

export function doctorName(application: Application): string {
  const name = formatFullName(
    application.doctorFirstName,
    application.doctorLastName,
    "",
  );
  return name ? `Dr. ${name}` : "Doctor name unavailable";
}

export function getAdminErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof ApiError) {
    if (error.status === 400) {
      return "Please check the entered details and try again.";
    }
    if (error.status === 403) {
      return "You don't have permission to perform this admin action.";
    }
    if (error.status === 404) {
      return "This record could not be found.";
    }
    if (error.status === 409) {
      return "This item has changed. Close this window and review the latest details.";
    }
  }
  return fallback;
}
