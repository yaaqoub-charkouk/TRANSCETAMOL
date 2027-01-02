import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import { ROLES } from "../types";
import type {
  FamilyRelationship,
  FamilyRequest,
  FamilyRequestCreated,
  FileUploadResponse,
  ResponsibleChild,
  SubmitFamilyRequestPayload,
} from "../types/family";

export function useMyChildren() {
  const { user, role, isAuthenticated } = useAuth();

  return useQuery<ResponsibleChild[]>({
    queryKey: ["family", "children"],
    queryFn: ({ signal }) =>
      secureFetch("/user/responsibles/me/patients", { signal }),
    enabled: isAuthenticated && !!user?.id && role === ROLES.PATIENT,
  });
}

export function useFamilyRequests() {
  const { user, role, isAuthenticated } = useAuth();

  return useQuery<FamilyRequest[]>({
    queryKey: ["family", "requests"],
    queryFn: ({ signal }) =>
      secureFetch("/administration/family/me/requests", { signal }),
    enabled: isAuthenticated && !!user?.id && role === ROLES.PATIENT,
  });
}

export function useSubmitFamilyRequest() {
  const queryClient = useQueryClient();

  return useMutation<FamilyRequestCreated, Error, SubmitFamilyRequestPayload>({
    mutationFn: (payload) =>
      secureFetch("/administration/family/me/requests", {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ["family", "requests"] });
    },
  });
}

export interface AddChildInput {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  relationship: FamilyRelationship;
  proofFile: File;
}

export function useSubmitAddChildRequest() {
  const queryClient = useQueryClient();

  return useMutation<FamilyRequestCreated, Error, AddChildInput>({
    mutationFn: async (input) => {
      const formData = new FormData();
      formData.append("file", input.proofFile);
      formData.append("category", "FAMILY_PROOF");

      const uploaded = (await secureFetch("/files/upload", {
        method: "POST",
        body: formData,
      })) as FileUploadResponse;

      return secureFetch("/administration/family/me/requests", {
        method: "POST",
        body: JSON.stringify({
          type: "ADD_CHILD",
          firstName: input.firstName.trim(),
          lastName: input.lastName.trim(),
          dateOfBirth: input.dateOfBirth,
          relationship: input.relationship,
          proofFileId: uploaded.id,
        }),
      });
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ["family", "requests"] });
    },
  });
}
