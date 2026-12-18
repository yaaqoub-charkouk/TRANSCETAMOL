import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import type { AiSource } from "../types/medical";
import type { AiSourceDetail } from "../components/features/ai/AiSourceDetailDrawer";
import { ApiError, secureFetch } from "../services/api";

function getSourceEndpoint(source: AiSource, patientId?: string): string {
  switch (source.category) {
    case "ALLERGIES":
      return `/medical/allergies/${source.id}`;
    case "CONSULTATIONS":
      return `/medical/consultations/${source.id}`;
    case "PRESCRIPTIONS":
      return `/medical/prescriptions/${source.id}`;
    case "TREATMENTS":
      return `/medical/treatments/${source.id}`;
    case "VACCINATIONS":
      return `/medical/vaccinations/${source.id}`;
    case "REPORTS":
      return `/medical/reports/${source.id}`;
    case "OVERVIEW":
      return patientId
        ? `/medical/patients/${patientId}/folder/overview`
        : "/medical/folders/me/overview";
  }
}

export function useMedicalSourceDetail(
  source: AiSource | null,
  patientId?: string,
) {
  const { user, isAuthenticated } = useAuth();
  const userId = user?.id;

  return useQuery<AiSourceDetail>({
    queryKey: [
      "medical",
      "source",
      userId,
      source?.category,
      source?.id,
      patientId ?? "me",
    ],
    queryFn: async ({ signal }) => {
      if (!source) throw new Error("No source selected");
      const endpoint = getSourceEndpoint(source, patientId);
      const data = await secureFetch(endpoint, { signal });
      return { category: source.category, data: data } as AiSourceDetail;
    },
    enabled: isAuthenticated && !!userId && !!source,
    retry: (failureCount, error) => {
      if (
        error instanceof ApiError &&
        (error.status === 403 || error.status === 404)
      )
        return false;
      return failureCount < 1;
    },
  });
}
