import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type { DoctorChatConversation } from "../types/medical";

export function useOpenConversation() {
  const { user } = useAuth();
  const userId = user?.id;
  const queryClient = useQueryClient();

  return useMutation<DoctorChatConversation, Error, string>({
    mutationFn: (targetUserId) =>
      secureFetch(`/chat/conversations/doctor-patient/${targetUserId}`, {
        method: "POST",
      }),
    onSuccess: async () => {
      if (!userId) return;
      await queryClient.invalidateQueries({
        queryKey: ["chat", userId],
        exact: true,
      });
    },
  });
}
