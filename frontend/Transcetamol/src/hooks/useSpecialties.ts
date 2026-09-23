import { useQuery } from "@tanstack/react-query";
import type { Specialty } from "../types";
import { secureFetch } from "../services/api";

export function useSpecialties() {
  return useQuery({
    queryKey: ["specialties"],
    queryFn: () => secureFetch("/user/specialties") as Promise<Specialty[]>,
    staleTime: 20 * 60 * 1000,
  });
}

export function useSpecialty(id: string | undefined | null) {
  return useQuery({
    queryKey: ["specialty", id],
    queryFn: () => secureFetch(`/user/specialties/${id!}`) as Promise<Specialty>,
    staleTime: 20 * 60 * 1000,
    enabled: !!id,
  });
}
