import {
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { secureFetch } from "../services/api";
import type { User } from "../types";
import type { UserProfileFormValues } from "../forms/UserProfilePageForm";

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
