import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type { ChatReadResponse } from "../types/medical";

interface MarkConversationReadInput {
  conversationId: string;
  throughMessageId: string;
}

export function useMarkConversationRead() {
  const { user } = useAuth();
  const userId = user?.id;
  const queryClient = useQueryClient();

  return useMutation<ChatReadResponse, Error, MarkConversationReadInput>({
    mutationFn: ({ conversationId, throughMessageId }) =>
      secureFetch(`/chat/conversations/${conversationId}/read`, {
        method: "PUT",
        body: JSON.stringify({ throughMessageId }),
      }),
    onSuccess: (data, { conversationId }) => {
      if (!userId || data.updatedMessages === 0) return;
      void queryClient.invalidateQueries({
        queryKey: ["chat", userId],
        exact: true,
      });
      void queryClient.invalidateQueries({
        queryKey: ["chat", userId, "messages", conversationId],
        exact: true,
      });
    },
  });
}
