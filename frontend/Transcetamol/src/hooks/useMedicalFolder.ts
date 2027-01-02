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
  patientId?: string,
): Promise<PatientMedicalFolderResponse | null> {
  const endpoint = patientId
    ? `/medical/patients/${patientId}/folder`
    : "/medical/folders/me";
  try {
    return await secureFetch(endpoint, { signal });
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null;
    throw error;
  }
}

export function useMedicalFolder(patientId?: string) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  const scopeKey = patientId ?? user?.id;
  return useQuery({
    queryKey: ["medical-folder", scopeKey, "header"],
    queryFn: ({ signal }) => getMedicalFolder(signal, patientId),
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useMedicalFolderOverview(enabled: boolean, patientId?: string) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  const scopeKey = patientId ?? user?.id;
  const endpoint = patientId
    ? `/medical/patients/${patientId}/folder/overview`
    : "/medical/folders/me/overview";
  return useQuery<MedicalFolderOverviewResponse | null>({
    queryKey: ["medical-folder", scopeKey, "overview"],
    queryFn: ({ signal }) => secureFetch(endpoint, { signal }),
    enabled: enabled && isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useConsultationDetails(consultationId: string | undefined) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery<ConsultationDetailsResponse | null>({
    queryKey: ["medical-folder", user?.id, "consultation", consultationId],
    queryFn: async ({ signal }) => {
      try {
        return await secureFetch(`/medical/consultations/${consultationId}`, {
          signal,
        });
      } catch (error) {
        if (error instanceof ApiError && error.status === 404) return null;
        throw error;
      }
    },
    enabled: isAuthenticated && !isMockAuth && !!user?.id && !!consultationId,
  });
}
