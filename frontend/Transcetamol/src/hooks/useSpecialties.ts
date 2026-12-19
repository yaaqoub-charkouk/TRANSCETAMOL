import { useQuery } from "@tanstack/react-query";
import type { Specialty } from "../types";
import { ApiError, secureFetch } from "../services/api";

export function useSpecialties() {
  return useQuery<Specialty[]>({
    queryKey: ["specialties"],
    queryFn: async ({ signal }) => {
      const url = new URL(
        "/api/user/specialties",
        import.meta.env.VITE_API_GATEWAY_URL,
      );
      const response = await fetch(url, { signal });
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
    staleTime: 20 * 60 * 1000,
  });
}

export function useSpecialty(id: string | undefined | null) {
  return useQuery({
    queryKey: ["specialty", id],
    queryFn: () =>
      secureFetch(`/user/specialties/${id!}`) as Promise<Specialty>,
    staleTime: 20 * 60 * 1000,
    enabled: !!id,
  });
}
