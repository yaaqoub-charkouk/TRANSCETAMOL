import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import { ROLES } from "../types";
import type { DoctorPatientResponse } from "../types/medical";

export function useDoctorPatients() {
  const { user, role, isAuthenticated } = useAuth();
  const userId = user?.id;

  return useQuery<DoctorPatientResponse[]>({
    queryKey: ["doctor", "patients", userId],
    queryFn: ({ signal }) =>
      secureFetch("/user/doctors/me/patients", { signal }),
    enabled: isAuthenticated && !!userId && role === ROLES.DOCTOR,
  });
}
