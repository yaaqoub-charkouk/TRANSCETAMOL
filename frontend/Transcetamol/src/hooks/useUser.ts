import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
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

export function useUpdatePatient() {
  const { user } = useAuth();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: PatientProfileInput) =>
      secureFetch("/user/patients/me", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }) as Promise<Patient>,
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: ["roleProfile", "PATIENT", user?.id],
      });
      void queryClient.invalidateQueries({
        queryKey: ["medical-folder", user?.id, "header"],
      });
    },
  });
}

export function useUpdateDoctor(id: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: DoctorProfileInput) =>
      secureFetch("/user/doctors/me", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      }) as Promise<Doctor>,
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["roleProfile", "DOCTOR", id],
      });
    },
  });
}

export function useUpdatePassword() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (
      data: UpdatePasswordInput & {
        userId: string;
        userName: string;
        currentPassword: string;
      },
    ) =>
      secureFetch(`/registration/password/update/${data.userId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          userName: data.userName,
          currentPassword: data.currentPassword,
          newPassword: data["password-new"],
          confirmPassword: data["password-confirm"],
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["currentUser"] });
    },
  });
}

export function useUpdateEmail() {
  // const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: {
      email: string;
      password: string;
      userId: string;
      userName: string;
    }) =>
      secureFetch(`/registration/user-info/update`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          userName: data.userName,
          email: data.email,
          password: data.password,
        }),
      }),
    // onSuccess: () => {
    //   queryClient.invalidateQueries({ queryKey: ["currentUser"] });
    // },
  });
}
