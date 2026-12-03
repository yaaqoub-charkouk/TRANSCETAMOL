import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import type { DoctorPublicResponse, MyDoctorsResponse } from "../types/medical";

export function useMyDoctors() {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery<MyDoctorsResponse[]>({
    queryKey: ["my-doctors", user?.id],
    queryFn: ({ signal }) =>
      secureFetch("/user/patients/me/doctors", { signal }),
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useDoctorProfile(doctorId: string | undefined) {
  return useQuery<DoctorPublicResponse>({
    queryKey: ["doctor-profile", doctorId],
    queryFn: async ({ signal }) => {
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/user/doctors/${doctorId}/public`,
        { signal },
      );
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
    enabled: !!doctorId,
  });
}
