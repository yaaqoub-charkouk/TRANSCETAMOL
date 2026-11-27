import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import type { PatientMedicalFolderResponse } from "../types/medical";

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
