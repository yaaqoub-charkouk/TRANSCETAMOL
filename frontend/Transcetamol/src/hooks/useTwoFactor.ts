import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { secureFetch } from "../services/api";

export type TwoFactorStatus = {
  success: boolean;
  enabled: boolean;
  setupPending: boolean;
};

export function useTwoFactorStatus(options?: {
  enabled?: boolean;
  userId?: string;
}) {
  return useQuery({
    queryKey: ["twoFactorStatus", options?.userId],
    queryFn: () =>
      secureFetch("/registration/2fa/state") as Promise<TwoFactorStatus>,
    enabled: (options?.enabled ?? true) && !!options?.userId,
    retry: false,
  });
}

export function useEnableTwoFactor() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () =>
      secureFetch("/registration/2fa/enable", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["twoFactorStatus"] });
    },
  });
}

export function useDisableTwoFactor() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () =>
      secureFetch("/registration/2fa/disable", {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["twoFactorStatus"] });
    },
  });
}
