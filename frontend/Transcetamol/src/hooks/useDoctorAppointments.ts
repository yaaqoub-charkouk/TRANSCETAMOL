import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import type {
  AppointmentStatus,
  ApproveAppointmentRequestResponse,
  AvailableSlotsResponse,
  CancelAppointmentResponse,
  DoctorAppointmentsPageResponse,
  PendingRequestsPageResponse,
  RejectAppointmentRequestResponse,
  RescheduleAppointmentResponse,
} from "../types/appointment";

export interface DoctorAppointmentsQueryParams {
  doctorId?: string;
  status?: AppointmentStatus | AppointmentStatus[];
  search?: string;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
  sort?: "startsAt,asc" | "startsAt,desc";
  enabled?: boolean;
}

export interface DoctorPendingRequestsQueryParams {
  doctorId?: string;
  search?: string;
  page?: number;
  size?: number;
  enabled?: boolean;
}

export interface DoctorAvailableSlotsParams {
  doctorId?: string;
  from: string;
  to: string;
  enabled?: boolean;
}

// Queries
export function useDoctorAppointments(
  params: DoctorAppointmentsQueryParams = {},
) {
  const { user, isAuthenticated } = useAuth();
  const targetDoctorId = params.doctorId ?? user?.id;
  const statuses = params.status
    ? Array.isArray(params.status)
      ? params.status
      : [params.status]
    : [];
  const search = params.search?.trim() || "";
  const page = params.page ?? 0;
  const size = params.size ?? 10;
  const sort = params.sort ?? "startsAt,asc";

  return useQuery<DoctorAppointmentsPageResponse>({
    queryKey: [
      "doctor",
      "appointments",
      targetDoctorId,
      statuses.join(","),
      search,
      params.from ?? "",
      params.to ?? "",
      page,
      size,
      sort,
    ],
    enabled: (params.enabled ?? true) && isAuthenticated && !!targetDoctorId,
    queryFn: () => {
      const query = new URLSearchParams();
      for (const status of statuses) {
        query.append("status", status);
      }
      if (search) query.set("search", search);
      if (params.from) query.set("from", params.from);
      if (params.to) query.set("to", params.to);
      query.set("page", String(page));
      query.set("size", String(size));
      query.set("sort", sort);

      return secureFetch(
        `/appointment/doctors/${targetDoctorId}/appointments?${query.toString()}`,
      );
    },
  });
}

export function useDoctorPendingRequests(
  params: DoctorPendingRequestsQueryParams = {},
) {
  const { user, isAuthenticated } = useAuth();
  const targetDoctorId = params.doctorId ?? user?.id;
  const search = params.search?.trim() || "";
  const page = params.page ?? 0;
  const size = params.size ?? 10;

  return useQuery<PendingRequestsPageResponse>({
    queryKey: [
      "doctor",
      "appointment-requests",
      targetDoctorId,
      "list",
      search,
      page,
      size,
    ],
    enabled: (params.enabled ?? true) && isAuthenticated && !!targetDoctorId,
    queryFn: () => {
      const query = new URLSearchParams({
        doctorId: targetDoctorId!,
        page: String(page),
        size: String(size),
      });
      if (search) query.set("search", search);

      return secureFetch(
        `/appointment/appointments/pending?${query.toString()}`,
      );
    },
  });
}

export function useDoctorPendingRequestsCount(doctorId?: string) {
  const { user, isAuthenticated } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useQuery<number>({
    queryKey: ["doctor", "appointment-requests", targetDoctorId, "count"],
    enabled: isAuthenticated && !!targetDoctorId,
    queryFn: async () => {
      const query = new URLSearchParams({
        doctorId: targetDoctorId!,
        page: "0",
        size: "1",
      });
      const data = (await secureFetch(
        `/appointment/appointments/pending?${query.toString()}`,
      )) as PendingRequestsPageResponse;
      return data.totalElements ?? data.count ?? 0;
    },
  });
}

export function useDoctorAvailableSlots({
  doctorId,
  from,
  to,
  enabled = true,
}: DoctorAvailableSlotsParams) {
  const { user, isAuthenticated } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;
  const isValidRange = Boolean(from && to && from <= to);

  return useQuery<AvailableSlotsResponse | null>({
    queryKey: ["doctor", "slots", targetDoctorId, from, to],
    enabled: enabled && isAuthenticated && !!targetDoctorId && isValidRange,
    queryFn: async () => {
      const query = new URLSearchParams({ from, to });
      try {
        return (await secureFetch(
          `/appointment/doctors/${targetDoctorId}/slots?${query.toString()}`,
        )) as AvailableSlotsResponse;
      } catch (error) {
        if (error instanceof ApiError && error.status === 404) {
          return null;
        }
        throw error;
      }
    },
  });
}

// Mutations
function invalidateDoctorAppointmentCaches(
  queryClient: ReturnType<typeof useQueryClient>,
  doctorId?: string,
) {
  void queryClient.invalidateQueries({
    queryKey: ["doctor", "appointments", doctorId],
  });
  void queryClient.invalidateQueries({
    queryKey: ["doctor", "appointment-requests", doctorId],
  });
  void queryClient.invalidateQueries({
    queryKey: ["doctor", "slots", doctorId],
  });
}

export function useCancelAppointment(doctorId?: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useMutation<CancelAppointmentResponse, Error, string>({
    mutationFn: (appointmentId) =>
      secureFetch(`/appointment/appointments/${appointmentId}/cancel`, {
        method: "POST",
      }),
    onSuccess: () =>
      invalidateDoctorAppointmentCaches(queryClient, targetDoctorId),
  });
}

export function useRescheduleAppointment(doctorId?: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useMutation<
    RescheduleAppointmentResponse,
    Error,
    { appointmentId: string; newSlotId: string }
  >({
    mutationFn: ({ appointmentId, newSlotId }) =>
      secureFetch(`/appointment/appointments/${appointmentId}/reschedule`, {
        method: "POST",
        body: JSON.stringify({ newSlotId }),
      }),
    onSuccess: () =>
      invalidateDoctorAppointmentCaches(queryClient, targetDoctorId),
  });
}

export function useApproveAppointmentRequest(doctorId?: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useMutation<ApproveAppointmentRequestResponse, Error, string>({
    mutationFn: (requestId) =>
      secureFetch(`/appointment/appointment-requests/${requestId}/approve`, {
        method: "POST",
      }),
    onSuccess: () =>
      invalidateDoctorAppointmentCaches(queryClient, targetDoctorId),
  });
}

export function useRejectAppointmentRequest(doctorId?: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useMutation<RejectAppointmentRequestResponse, Error, string>({
    mutationFn: (requestId) =>
      secureFetch(`/appointment/appointment-requests/${requestId}/reject`, {
        method: "POST",
      }),
    onSuccess: () =>
      invalidateDoctorAppointmentCaches(queryClient, targetDoctorId),
  });
}
