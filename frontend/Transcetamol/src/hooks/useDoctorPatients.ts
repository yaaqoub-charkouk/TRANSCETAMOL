import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import { ROLES } from "../types";
import type { DoctorPatientResponse, FriendResponse } from "../types/medical";

export type ConsultationStartMode = "IN_PERSON" | "ONLINE";

export interface StartConsultationResponse {
  id: string;
  status: "OPEN" | "CLOSED";
  mode: ConsultationStartMode;
  startedAt: string;
}

export interface DoctorPatientsQueryParams {
  search?: string;
  status?: DoctorPatientResponse["status"];
  primaryDoctor?: boolean;
  page?: number;
  size?: number;
}

export interface DoctorPatientsPage {
  content: DoctorPatientResponse[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export function useDoctorPatients(params: DoctorPatientsQueryParams = {}) {
  const { user, role, isAuthenticated } = useAuth();
  const userId = user?.id;
  const search = params.search?.trim() || undefined;
  const status = params.status;
  const primaryDoctor = params.primaryDoctor ? true : undefined;
  const page = params.page ?? 0;
  const size = params.size ?? 10;

  const queryParams = new URLSearchParams({
    page: String(page),
    size: String(size),
  });
  if (search) queryParams.set("search", search);
  if (status) queryParams.set("status", status);
  if (primaryDoctor) queryParams.set("primaryDoctor", "true");

  return useQuery<DoctorPatientsPage>({
    queryKey: [
      "doctor",
      "patients",
      userId,
      { search, status, primaryDoctor, page, size },
    ],
    queryFn: ({ signal }) =>
      secureFetch(`/user/doctors/me/patients?${queryParams}`, { signal }),
    enabled: isAuthenticated && !!userId && role === ROLES.DOCTOR,
    placeholderData: keepPreviousData,
  });
}

export function useDoctorFriends(status: FriendResponse["friendshipStatus"]) {
  const { user, role, isAuthenticated } = useAuth();
  const userId = user?.id;

  return useQuery<FriendResponse[]>({
    queryKey: ["doctor", "friends", userId, status],
    queryFn: ({ signal }) =>
      secureFetch(`/user/doctors/me/friends?status=${status}`, { signal }),
    enabled: isAuthenticated && !!userId && role === ROLES.DOCTOR,
    refetchOnWindowFocus: "always",
  });
}

function useInvalidateDoctorFriendships() {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const userId = user?.id;

  return () => {
    void queryClient.invalidateQueries({
      queryKey: ["doctor", "friends", userId],
    });
    void queryClient.invalidateQueries({
      queryKey: ["chat-contacts", userId],
    });
    void queryClient.invalidateQueries({
      queryKey: ["friend-presence", userId],
    });
  };
}

export function useAcceptDoctorFriend() {
  const invalidate = useInvalidateDoctorFriendships();

  return useMutation<void, Error, string>({
    mutationFn: (patientId) =>
      secureFetch(`/user/doctors/me/friends/${patientId}/accept`, {
        method: "POST",
      }),
    onSuccess: invalidate,
  });
}

export function useRemoveDoctorFriend() {
  const invalidate = useInvalidateDoctorFriendships();

  return useMutation<void, Error, string>({
    mutationFn: (patientId) =>
      secureFetch(`/user/doctors/me/friends/${patientId}`, {
        method: "DELETE",
      }),
    onSuccess: invalidate,
  });
}

export function useStartConsultation() {
  return useMutation<
    StartConsultationResponse,
    Error,
    { patientId: string; mode: ConsultationStartMode }
  >({
    mutationFn: (payload) =>
      secureFetch("/medical/consultations", {
        method: "POST",
        body: JSON.stringify(payload),
      }),
  });
}
