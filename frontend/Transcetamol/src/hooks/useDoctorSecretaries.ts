import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import { ROLES } from "../types";
import {
  sortSecretaryAssignments,
  type DoctorSecretaryAssignment,
  type SecretarySearchResult,
} from "../types/secretary";

export const secretaryKeys = {
  list: (userId?: string) => ["doctor", "secretaries", userId] as const,
  search: (query: string) =>
    ["doctor", "secretaries", "search", query] as const,
};

export function getSecretaryErrorMessage(
  error: unknown,
  fallback: string,
): string {
  if (error instanceof ApiError) {
    if (error.status === 400) {
      return "Invalid secretary selection. Please try again.";
    }
    if (error.status === 403) {
      return "You don't have permission to manage secretaries.";
    }
    if (error.status === 404) {
      return "The selected secretary or assignment couldn't be found.";
    }
    if (error.status === 409) {
      return "This secretary is already actively assigned to your workspace.";
    }
  }
  return fallback;
}

export function useDoctorSecretaries() {
  const { isAuthenticated, role, user } = useAuth();

  return useQuery<DoctorSecretaryAssignment[]>({
    queryKey: secretaryKeys.list(user?.id),
    queryFn: async () => {
      const data = (await secureFetch(
        "/user/doctors/me/secretaries",
      )) as DoctorSecretaryAssignment[];
      return sortSecretaryAssignments(data);
    },
    enabled: isAuthenticated && role === ROLES.DOCTOR && !!user?.id,
  });
}

export function useSearchSecretaries(query: string) {
  const { isAuthenticated, role } = useAuth();
  const trimmed = query.trim();

  return useQuery<SecretarySearchResult[]>({
    queryKey: secretaryKeys.search(trimmed),
    queryFn: ({ signal }) => {
      const params = new URLSearchParams({ q: trimmed, role: "SECRETARY" });
      return secureFetch(`/user/users/search?${params.toString()}`, {
        signal,
      }) as Promise<SecretarySearchResult[]>;
    },
    enabled: isAuthenticated && role === ROLES.DOCTOR && trimmed.length > 0,
  });
}

export function useAssignSecretary() {
  const queryClient = useQueryClient();
  const { user } = useAuth();

  return useMutation<void, Error, string>({
    mutationFn: (secretaryId) => {
      const params = new URLSearchParams({ secretaryId });
      return secureFetch(`/user/doctors/me/secretaries?${params.toString()}`, {
        method: "POST",
      });
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: secretaryKeys.list(user?.id),
      });
    },
  });
}

export function useRemoveSecretary() {
  const queryClient = useQueryClient();
  const { user } = useAuth();

  return useMutation<void, Error, string>({
    mutationFn: (secretaryId) =>
      secureFetch(`/user/doctors/me/secretaries/${secretaryId}`, {
        method: "DELETE",
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: secretaryKeys.list(user?.id),
      });
    },
  });
}
