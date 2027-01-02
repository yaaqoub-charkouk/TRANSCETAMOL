import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch, secureUpload } from "../services/api";
import { ROLES } from "../types";
import {
  getFileCategoryForDocumentType,
  type ApplicantDoctorProfile,
  type CreateVerificationApplicationPayload,
  type MyDoctorVerificationResponse,
  type RemoveVerificationDocumentInput,
  type SubmitVerificationInput,
  type UpdateVerificationApplicationPayload,
  type UploadVerificationDocumentInput,
  type VerificationApplicationDetail,
  type VerificationApplicationPage,
  type VerificationDocument,
  type WithdrawVerificationInput,
} from "../types/verification";

interface FileUploadResponse {
  id: string;
}

export const verificationKeys = {
  all: ["doctor-verification"] as const,
  status: (userId?: string) =>
    ["doctor-verification", "status", userId] as const,
  doctorProfile: (userId?: string) =>
    ["doctor-verification", "doctor-profile", userId] as const,
  cases: (userId?: string, page?: number, size?: number) =>
    ["doctor-verification", "cases", userId, page, size] as const,
  application: (userId?: string, applicationId?: string | null) =>
    ["doctor-verification", "application", userId, applicationId] as const,
};

export function getVerificationErrorMessage(
  error: unknown,
  fallback: string,
): string {
  if (error instanceof ApiError) {
    if (error.status === 400) {
      return "Please check the fields and dates, then try again.";
    }
    if (error.status === 403) {
      return "You don't have permission to perform this verification action.";
    }
    if (error.status === 404) {
      return "The verification application or document couldn't be found.";
    }
    if (error.status === 409) {
      return "This action conflicts with your current verification status. Refresh and try again.";
    }
    if (error.status === 413) {
      return "The selected file is too large. Please choose a smaller file.";
    }
    if (error.status === 422) {
      return "A verification rule wasn't met. Check your doctor profile license number, file format, and required documents.";
    }
  }
  return fallback;
}

export function useMyDoctorVerification() {
  const { isAuthenticated, role, user } = useAuth();

  return useQuery<MyDoctorVerificationResponse>({
    queryKey: verificationKeys.status(user?.id),
    queryFn: () => secureFetch("/doctor-verifications/me"),
    enabled: isAuthenticated && role === ROLES.DOCTOR_APPLICANT && !!user?.id,
    refetchInterval: (query) => {
      const data = query.state.data;
      return data?.verificationStatus === "VERIFIED" &&
        data.accessSyncStatus === "PENDING"
        ? 4000
        : false;
    },
  });
}

export function useApplicantDoctorProfile() {
  const { isAuthenticated, role, user } = useAuth();

  return useQuery<ApplicantDoctorProfile>({
    queryKey: verificationKeys.doctorProfile(user?.id),
    queryFn: () => secureFetch("/user/doctors/me"),
    enabled: isAuthenticated && role === ROLES.DOCTOR_APPLICANT && !!user?.id,
  });
}

export function useMyVerificationCases(page = 0, size = 10) {
  const { isAuthenticated, role, user } = useAuth();

  return useQuery<VerificationApplicationPage>({
    queryKey: verificationKeys.cases(user?.id, page, size),
    queryFn: () =>
      secureFetch(`/doctor-verifications/me/cases?page=${page}&size=${size}`),
    enabled: isAuthenticated && role === ROLES.DOCTOR_APPLICANT && !!user?.id,
  });
}

export function useVerificationApplication(applicationId: string | null) {
  const { isAuthenticated, role, user } = useAuth();

  return useQuery<VerificationApplicationDetail>({
    queryKey: verificationKeys.application(user?.id, applicationId),
    queryFn: () =>
      secureFetch(`/doctor-verifications/applications/${applicationId}`),
    enabled:
      isAuthenticated &&
      role === ROLES.DOCTOR_APPLICANT &&
      !!user?.id &&
      !!applicationId,
  });
}

export function useCreateVerificationApplication() {
  const queryClient = useQueryClient();

  return useMutation<string, Error, CreateVerificationApplicationPayload>({
    mutationFn: (payload) =>
      secureFetch("/doctor-verifications/applications", {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}

export function useUpdateVerificationDraft() {
  const queryClient = useQueryClient();

  return useMutation<
    void,
    Error,
    { applicationId: string; payload: UpdateVerificationApplicationPayload }
  >({
    mutationFn: ({ applicationId, payload }) =>
      secureFetch(`/doctor-verifications/applications/${applicationId}`, {
        method: "PATCH",
        body: JSON.stringify(payload),
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}

export function useAddVerificationDocument() {
  const queryClient = useQueryClient();

  return useMutation<
    VerificationDocument,
    Error,
    UploadVerificationDocumentInput
  >({
    mutationFn: async (input) => {
      const formData = new FormData();
      formData.append("file", input.file);
      formData.append(
        "category",
        getFileCategoryForDocumentType(input.documentType),
      );

      const uploaded = (await secureUpload(
        "/files/upload",
        formData,
        input.onUploadProgress,
      )) as FileUploadResponse;

      return secureFetch(
        `/doctor-verifications/applications/${input.applicationId}/documents`,
        {
          method: "POST",
          body: JSON.stringify({
            fileId: uploaded.id,
            documentType: input.documentType,
            documentNumber: input.documentNumber || null,
            issuingAuthority: input.issuingAuthority || null,
            issuingCountry: input.issuingCountry || null,
            issuedOn: input.issuedOn || null,
            expiresOn: input.expiresOn || null,
          }),
        },
      );
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}

export function useRemoveVerificationDocument() {
  const queryClient = useQueryClient();

  return useMutation<void, Error, RemoveVerificationDocumentInput>({
    mutationFn: ({ applicationId, documentId }) =>
      secureFetch(
        `/doctor-verifications/applications/${applicationId}/documents/${documentId}`,
        { method: "DELETE" },
      ),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}

export function useSubmitVerificationApplication() {
  const queryClient = useQueryClient();

  return useMutation<void, Error, SubmitVerificationInput>({
    mutationFn: ({ applicationId, declarationAccepted }) =>
      secureFetch(
        `/doctor-verifications/applications/${applicationId}/submit`,
        {
          method: "POST",
          body: JSON.stringify({ declarationAccepted }),
        },
      ),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}

export function useWithdrawVerificationApplication() {
  const queryClient = useQueryClient();

  return useMutation<void, Error, WithdrawVerificationInput>({
    mutationFn: ({ applicationId, reason }) =>
      secureFetch(
        `/doctor-verifications/applications/${applicationId}/withdraw`,
        {
          method: "POST",
          body: JSON.stringify(reason ? { reason } : {}),
        },
      ),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: verificationKeys.all });
    },
  });
}
