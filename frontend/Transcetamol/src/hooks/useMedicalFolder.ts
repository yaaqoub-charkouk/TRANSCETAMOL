import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import {
  type ConsultationDetailsResponse,
  type MedicalFolderOverviewResponse,
  type PatientMedicalFolderResponse,
} from "../types/medical";

async function getMedicalFolder(
  signal: AbortSignal,
): Promise<PatientMedicalFolderResponse | null> {
  try {
    return await secureFetch("/medical/folders/me", { signal });
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null;
    throw error;
  }
}

export function useMedicalFolder() {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery({
    queryKey: ["medical-folder", user?.id, "header"],
    queryFn: ({ signal }) => getMedicalFolder(signal),
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useMedicalFolderOverview(enabled: boolean) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery<MedicalFolderOverviewResponse | null>({
    queryKey: ["medical-folder", user?.id, "overview"],
    queryFn: ({ signal }) =>
      secureFetch("/medical/folders/me/overview", { signal }),
    enabled: enabled && isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useConsultationDetails(consultationId: string | undefined) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery<ConsultationDetailsResponse | null>({
    queryKey: ["medical-folder", user?.id, "consultation", consultationId],
    queryFn: async ({ signal }) => {
      try {
        return await secureFetch(
          `/medical/consultations/${consultationId}`,
          { signal },
        );
      } catch (error) {
        if (error instanceof ApiError && error.status === 404) return null;
        throw error;
      }
    },
    enabled: isAuthenticated && !isMockAuth && !!user?.id && !!consultationId,
  });
}
