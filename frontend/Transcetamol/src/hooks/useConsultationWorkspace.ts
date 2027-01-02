import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type {
  ClinicalAssessmentPayload,
  CreateAllergyPayload,
  CreateDiagnosisPayload,
  CreatePrescriptionItemPayload,
  CreatePrescriptionPayload,
  CreatePrescriptionResponse,
  DoctorNotePayload,
  DoctorNoteResponse,
  UpdateChiefComplaintPayload,
  UpdateChiefComplaintResponse,
  UpdateDiagnosisPayload,
  UpdatePrescriptionItemPayload,
  UpdatePrescriptionPayload,
} from "../types/consultation";
import type {
  AllergyResponse,
  ClinicalAssessmentResponse,
  ConsultationDetailsResponse,
  DiagnosisResponse,
  PrescriptionItemResponse,
} from "../types/medical";

// Cache helpers

function useConsultationCacheActions(consultationId: string) {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const queryKey = [
    "medical-folder",
    user?.id,
    "consultation",
    consultationId,
  ] as const;

  const patchConsultation = (
    updater: (prev: ConsultationDetailsResponse) => ConsultationDetailsResponse,
  ) => {
    queryClient.setQueryData<ConsultationDetailsResponse | null>(
      queryKey,
      (prev) => (prev ? updater(prev) : prev),
    );
  };

  const invalidateConsultation = () => {
    void queryClient.invalidateQueries({ queryKey });
  };

  return { queryClient, patchConsultation, invalidateConsultation };
}

// Clinical notes & assessment

export function useUpdateChiefComplaint(consultationId: string) {
  const { patchConsultation } = useConsultationCacheActions(consultationId);

  return useMutation<
    UpdateChiefComplaintResponse,
    Error,
    UpdateChiefComplaintPayload
  >({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/chief-complaint`, {
        method: "PATCH",
        body: JSON.stringify(payload),
      }),
    onSuccess: (data) => {
      patchConsultation((prev) => ({
        ...prev,
        chiefComplaint: data.chiefComplaint,
      }));
    },
  });
}

export function useUpdateClinicalAssessment(consultationId: string) {
  const { patchConsultation } = useConsultationCacheActions(consultationId);

  return useMutation<
    ClinicalAssessmentResponse,
    Error,
    ClinicalAssessmentPayload
  >({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/assessment`, {
        method: "PUT",
        body: JSON.stringify(payload),
      }),
    onSuccess: (data) => {
      patchConsultation((prev) => ({
        ...prev,
        clinicalAssessment: data,
      }));
    },
  });
}

export function useUpdateDoctorNote(consultationId: string) {
  const { patchConsultation } = useConsultationCacheActions(consultationId);

  return useMutation<DoctorNoteResponse, Error, DoctorNotePayload>({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/note`, {
        method: "PUT",
        body: JSON.stringify(payload),
      }),
    onSuccess: (data) => {
      patchConsultation((prev) => ({
        ...prev,
        doctorNote: data,
      }));
    },
  });
}

// Diagnoses

export function useCreateDiagnosis(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<DiagnosisResponse, Error, CreateDiagnosisPayload>({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/diagnoses`, {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    onSuccess: invalidateConsultation,
  });
}

export function useUpdateDiagnosis(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<
    DiagnosisResponse,
    Error,
    { diagnosisId: string; payload: UpdateDiagnosisPayload }
  >({
    mutationFn: ({ diagnosisId, payload }) =>
      secureFetch(
        `/medical/consultations/${consultationId}/diagnoses/${diagnosisId}`,
        {
          method: "PATCH",
          body: JSON.stringify(payload),
        },
      ),
    onSuccess: invalidateConsultation,
  });
}

export function useDeleteDiagnosis(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<void, Error, string>({
    mutationFn: (diagnosisId) =>
      secureFetch(
        `/medical/consultations/${consultationId}/diagnoses/${diagnosisId}`,
        { method: "DELETE" },
      ),
    onSuccess: invalidateConsultation,
  });
}

// Prescription & items

export function useCreatePrescription(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<
    CreatePrescriptionResponse,
    Error,
    CreatePrescriptionPayload
  >({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/prescription`, {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    onSuccess: invalidateConsultation,
  });
}

export function useUpdatePrescription(consultationId: string) {
  const { patchConsultation } = useConsultationCacheActions(consultationId);

  return useMutation<
    CreatePrescriptionResponse,
    Error,
    UpdatePrescriptionPayload
  >({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/prescription`, {
        method: "PATCH",
        body: JSON.stringify(payload),
      }),
    onSuccess: (data) => {
      patchConsultation((prev) =>
        prev.prescription
          ? {
              ...prev,
              prescription: {
                ...prev.prescription,
                status: data.status,
                generalInstructions: data.generalInstructions,
                validUntil: data.validUntil,
              },
            }
          : prev,
      );
    },
  });
}

export function useDeletePrescription(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<void, Error, void>({
    mutationFn: () =>
      secureFetch(`/medical/consultations/${consultationId}/prescription`, {
        method: "DELETE",
      }),
    onSuccess: invalidateConsultation,
  });
}

export function useFinalizePrescription(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<CreatePrescriptionResponse, Error, void>({
    mutationFn: () =>
      secureFetch(
        `/medical/consultations/${consultationId}/prescription/finalize`,
        { method: "POST" },
      ),
    onSuccess: invalidateConsultation,
  });
}

export function useCreatePrescriptionItem(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<
    PrescriptionItemResponse,
    Error,
    CreatePrescriptionItemPayload
  >({
    mutationFn: (payload) =>
      secureFetch(
        `/medical/consultations/${consultationId}/prescription/items`,
        {
          method: "POST",
          body: JSON.stringify(payload),
        },
      ),
    onSuccess: invalidateConsultation,
  });
}

export function useUpdatePrescriptionItem(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<
    PrescriptionItemResponse,
    Error,
    { itemId: string; payload: UpdatePrescriptionItemPayload }
  >({
    mutationFn: ({ itemId, payload }) =>
      secureFetch(
        `/medical/consultations/${consultationId}/prescription/items/${itemId}`,
        {
          method: "PATCH",
          body: JSON.stringify(payload),
        },
      ),
    onSuccess: invalidateConsultation,
  });
}

export function useDeletePrescriptionItem(consultationId: string) {
  const { invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  return useMutation<void, Error, string>({
    mutationFn: (itemId) =>
      secureFetch(
        `/medical/consultations/${consultationId}/prescription/items/${itemId}`,
        { method: "DELETE" },
      ),
    onSuccess: invalidateConsultation,
  });
}

// Allergies & consultation

export function useCreateAllergy(consultationId: string, patientId: string) {
  const queryClient = useQueryClient();

  return useMutation<AllergyResponse, Error, CreateAllergyPayload>({
    mutationFn: (payload) =>
      secureFetch(`/medical/consultations/${consultationId}/allergies`, {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: ["medical-folder", patientId, "overview"],
      });
      void queryClient.invalidateQueries({
        queryKey: ["medical-folder", "allergies", patientId],
      });
    },
  });
}

export function useCloseConsultation(
  consultationId: string,
  patientId: string,
  options?: { deferInvalidation?: boolean },
) {
  const { queryClient, invalidateConsultation } =
    useConsultationCacheActions(consultationId);

  const invalidateAfterClose = () => {
    invalidateConsultation();
    void queryClient.invalidateQueries({
      queryKey: ["medical-folder", patientId],
    });
    void queryClient.invalidateQueries({
      queryKey: ["medical-folder", "consultations", patientId],
    });
    void queryClient.invalidateQueries({
      queryKey: ["doctor", "consultations"],
    });
  };

  const mutation = useMutation<void, Error, void>({
    mutationFn: () =>
      secureFetch(`/medical/consultations/${consultationId}/close`, {
        method: "POST",
      }),
    onSuccess: () => {
      if (!options?.deferInvalidation) {
        invalidateAfterClose();
      }
    },
  });

  return { ...mutation, invalidateAfterClose };
}

export function useCompleteQueueEntry() {
  return useMutation<void, Error, string>({
    mutationFn: (entryId) =>
      secureFetch(`/appointment/queue-entries/${entryId}/complete`, {
        method: "POST",
      }),
  });
}
