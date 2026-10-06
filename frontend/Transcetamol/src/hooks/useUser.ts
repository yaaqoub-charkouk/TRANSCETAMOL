import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { secureFetch } from "../services/api";
import type { Doctor, Patient, User } from "../types";
import type { UserProfileFormValues } from "../forms/UserProfilePageForm";
import type { UpdatePasswordInput } from "../utils/passwordUpdateSchema";
import type { PatientProfileInput } from "../forms/utils/PatientProfileSchema";
import type { DoctorProfileInput } from "../forms/utils/DoctorProfileSchema";

export function useCurrentUser(options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: ["currentUser"],
    queryFn: () => secureFetch("/user/users/me") as Promise<User>,
    enabled: options?.enabled,
  });
}

export function useUpdateUser() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: Partial<UserProfileFormValues>) =>
      secureFetch("/user/users/me", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }) as Promise<User>,
    onSuccess: (updatedUser) => {
      queryClient.setQueryData(["currentUser"], updatedUser);
    },
  });
}

export function useUpdatePatient(id: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: PatientProfileInput) =>
      secureFetch("/user/patients/" + id, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }) as Promise<Patient>,
    onSuccess: (updatedUser) => {
      queryClient.setQueryData(["patient"], updatedUser);
    },
  });
}

export function useUpdateDoctor(id: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: DoctorProfileInput) =>
      secureFetch("/user/doctors/" + id, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }) as Promise<Doctor>,
    onSuccess: (updatedUser) => {
      queryClient.setQueryData(["doctor"], updatedUser);
    },
  });
}

export function useUpdatePassword() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdatePasswordInput) =>
      secureFetch("/registration/update-password", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["currentUser"] });
    },
  });
}

export function useUpdateEmail() {
  // const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: { email: string; password: string }) =>
      secureFetch("/registration/update-email", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }),
    // onSuccess: () => {
    //   queryClient.invalidateQueries({ queryKey: ["currentUser"] });
    // },
  });
}
