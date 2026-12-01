import type {
  AllergyResponse,
  ConsultationResponse,
  MedicalReportResponse,
  PrescriptionResponse,
  TreatmentResponse,
  VaccinationResponse,
} from "../types/medical";
import { secureFetch } from "../services/api";
import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";

export type MedicalFolderItems = {
  treatments: TreatmentResponse;
  allergies: AllergyResponse;
  consultations: ConsultationResponse;
  vaccinations: VaccinationResponse;
  reports: MedicalReportResponse;
  prescriptions: PrescriptionResponse;
};

export interface Page<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export function useMedicalFolderPagination<
  Tab extends keyof MedicalFolderItems,
>(
  tab: Tab,
  page: number,
  size = 10,
  sort?: {
    field: string;
    direction: "asc" | "desc";
  },
) {
  const { user, isMockAuth, isAuthenticated } = useAuth();
  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
    ...(sort && {
      sort: `${sort.field},${sort.direction}`,
    }),
  });
  return useQuery({
    queryKey: ["medical-folder", tab, user?.id, page, size, sort],
    queryFn: () =>
      secureFetch(`/medical/folders/me/${tab}?${params}`) as Promise<
        Page<MedicalFolderItems[Tab]>
      >,
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

// export function useInfiniteQueryPagination(userId: string) {
//     return useInfiniteQuery({
//         queryKey:
//     })
// }
