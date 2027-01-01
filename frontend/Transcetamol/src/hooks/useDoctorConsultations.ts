import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import { ROLES } from "../types";
import type {
  DoctorConsultationItem,
  DoctorConsultationsParams,
} from "../types/consultation";
import type { Page } from "./usePagination";

export const doctorConsultationsKeys = {
  all: ["doctor", "consultations"] as const,
  list: (userId: string | undefined, params: DoctorConsultationsParams) =>
    ["doctor", "consultations", userId, params] as const,
};

export function useDoctorConsultations(params: DoctorConsultationsParams) {
  const { isAuthenticated, role, user } = useAuth();
  const normalizedParams: DoctorConsultationsParams = {
    page: params.page ?? 0,
    size: params.size ?? 10,
    ...(params.search?.trim() ? { search: params.search.trim() } : {}),
    ...(params.status ? { status: params.status } : {}),
    ...(params.mode ? { mode: params.mode } : {}),
    ...(params.from ? { from: params.from } : {}),
    ...(params.to ? { to: params.to } : {}),
  };

  return useQuery<Page<DoctorConsultationItem>>({
    queryKey: doctorConsultationsKeys.list(user?.id, normalizedParams),
    queryFn: ({ signal }) => {
      const searchParams = new URLSearchParams();
      searchParams.set("page", String(normalizedParams.page ?? 0));
      searchParams.set("size", String(normalizedParams.size ?? 10));
      if (normalizedParams.search) {
        searchParams.set("search", normalizedParams.search);
      }
      if (normalizedParams.status) {
        searchParams.set("status", normalizedParams.status);
      }
      if (normalizedParams.mode) {
        searchParams.set("mode", normalizedParams.mode);
      }
      if (normalizedParams.from) {
        searchParams.set("from", normalizedParams.from);
      }
      if (normalizedParams.to) {
        searchParams.set("to", normalizedParams.to);
      }

      return secureFetch(
        `/medical/consultations/me?${searchParams.toString()}`,
        { signal },
      );
    },
    enabled: isAuthenticated && role === ROLES.DOCTOR && Boolean(user?.id),
    placeholderData: keepPreviousData,
  });
}
