import { useQuery } from "@tanstack/react-query";
import { ApiError } from "../services/api";
import type { DoctorPublicResponse } from "../types/medical";

import type { ConsultationMode } from "../types";

export function usePublicDoctors() {
  return useQuery<DoctorPublicResponse[]>({
    queryKey: ["public-doctors"],
    queryFn: async ({ signal }) => {
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/user/doctors`,
        { signal },
      );
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
  });
}

export function useDoctorSearch(
  name: string,
  specialty: string,
  consultationMode: ConsultationMode,
  minExperience: number,
) {
  const searchName = name.trim();

  return useQuery<DoctorPublicResponse[]>({
    queryKey: [
      "doctor-directory",
      searchName,
      specialty,
      consultationMode,
      minExperience,
    ],
    queryFn: async ({ signal }) => {
      const url = new URL(
        "/api/user/doctors/search",
        import.meta.env.VITE_API_GATEWAY_URL,
      );

      url.searchParams.set("consultationMode", consultationMode);
      if (minExperience > 0)
        url.searchParams.set("minExperience", String(minExperience));
      if (searchName) url.searchParams.set("name", searchName);
      if (specialty) url.searchParams.set("specialty", specialty);

      const response = await fetch(url, { signal });
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
  });
}
