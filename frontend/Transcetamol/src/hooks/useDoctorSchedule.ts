import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import type {
  AvailabilityExceptionItem,
  ConfiguredDoctorSchedule,
  DoctorSchedulePayload,
  DoctorSchedulePolicy,
  SaveDoctorScheduleResponse,
  WeeklyAvailabilityItem,
} from "../types/schedule";

interface RawConfiguredScheduleResponse {
  DoctorSchedulePolicy: DoctorSchedulePolicy[];
  WeeklyAvailability: WeeklyAvailabilityItem[];
  AvailabilityExceptions: AvailabilityExceptionItem[];
}

function toHourMinute(time: string): string {
  return time.slice(0, 5);
}

function normalizeConfiguredSchedule(
  raw: RawConfiguredScheduleResponse,
): ConfiguredDoctorSchedule | null {
  const policy = raw.DoctorSchedulePolicy?.[0];
  if (!policy) return null;

  return {
    policy,
    weeklyAvailability: (raw.WeeklyAvailability ?? []).map((item) => ({
      ...item,
      startTime: toHourMinute(item.startTime),
      endTime: toHourMinute(item.endTime),
    })),
    availabilityExceptions: (raw.AvailabilityExceptions ?? []).map((item) => ({
      ...item,
      startTime: toHourMinute(item.startTime),
      endTime: toHourMinute(item.endTime),
    })),
  };
}

export function useDoctorSchedule(doctorId?: string) {
  const { user, isAuthenticated } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useQuery<ConfiguredDoctorSchedule | null>({
    queryKey: ["doctor", "schedule", targetDoctorId],
    enabled: isAuthenticated && !!targetDoctorId,
    queryFn: async () => {
      try {
        const raw = (await secureFetch(
          `/appointment/doctors/${targetDoctorId}/doctor-schedulePolicy-and-availability`,
        )) as RawConfiguredScheduleResponse;
        return normalizeConfiguredSchedule(raw);
      } catch (error) {
        if (error instanceof ApiError && error.status === 404) {
          return null;
        }
        throw error;
      }
    },
  });
}

export function useSaveDoctorSchedule(doctorId?: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const targetDoctorId = doctorId ?? user?.id;

  return useMutation<SaveDoctorScheduleResponse, Error, DoctorSchedulePayload>({
    mutationFn: (payload) => {
      if (!targetDoctorId) {
        return Promise.reject(new Error("Missing doctor identifier."));
      }
      return secureFetch(`/appointment/doctors/${targetDoctorId}/schedule`, {
        method: "POST",
        body: JSON.stringify(payload),
      });
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: ["doctor", "schedule", targetDoctorId],
      });
      void queryClient.invalidateQueries({
        queryKey: ["doctor", "slots", targetDoctorId],
      });
    },
  });
}
