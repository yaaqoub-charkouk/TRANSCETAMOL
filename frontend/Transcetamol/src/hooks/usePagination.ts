import type {
  AllergyResponse,
  ChatMessage,
  ConsultationResponse,
  MedicalReportResponse,
  PrescriptionResponse,
  TreatmentResponse,
  VaccinationResponse,
} from "../types/medical";
import { secureFetch } from "../services/api";
import { useInfiniteQuery, useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";

export type MedicalFolderItems = {
  treatments: TreatmentResponse;
  allergies: AllergyResponse;
  consultations: ConsultationResponse;
  vaccinations: VaccinationResponse;
  reports: MedicalReportResponse;
  prescriptions: PrescriptionResponse;
};

interface PageBase<T> {
  content: T[];
  size: number;
  totalElements: number;
  totalPages: number;
}
export interface Page<T> extends PageBase<T> {
  number: number;
  first: boolean;
  last: boolean;
}
export interface ChatPageResponse<T> extends PageBase<T> {
  page: number;
}

export interface SortOption {
  field: string;
  direction: "asc" | "desc";
}

export function useMedicalFolderPagination<
  Tab extends keyof MedicalFolderItems,
>(
  tab: Tab,
  page: number,
  size = 10,
  sort?: SortOption | SortOption[],
  patientId?: string,
) {
  const { user, isMockAuth, isAuthenticated } = useAuth();
  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
  });
  if (sort) {
    const sorts = Array.isArray(sort) ? sort : [sort];
    for (const { field, direction } of sorts) {
      params.append("sort", `${field},${direction}`);
    }
  }
  const scopeKey = patientId ?? user?.id;
  const basePath = patientId
    ? `/medical/patients/${patientId}/folder`
    : "/medical/folders/me";
  return useQuery({
    queryKey: ["medical-folder", tab, scopeKey, page, size, sort],
    queryFn: () =>
      secureFetch(`${basePath}/${tab}?${params}`) as Promise<
        Page<MedicalFolderItems[Tab]>
      >,
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useChatMessages(conversationId: string | null) {
  const { user, isAuthenticated } = useAuth();
  return useInfiniteQuery({
    queryKey: ["chat", user?.id, "messages", conversationId],
    enabled: isAuthenticated && !!user?.id && !!conversationId,
    initialPageParam: 0,
    queryFn: ({ pageParam, signal }): Promise<ChatPageResponse<ChatMessage>> =>
      secureFetch(
        `/chat/conversations/${conversationId}/messages?page=${pageParam}&size=20`,
        { signal },
      ),
    getNextPageParam: (lastPage) => {
      const nextPage = lastPage.page + 1;
      return nextPage < lastPage.totalPages ? nextPage : undefined;
    },
  });
}
