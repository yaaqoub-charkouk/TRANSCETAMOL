import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ROLES } from "../types";
import { secureFetch } from "../services/api";
import type { AiChatConversation } from "../types/medical";

export function useAiConversation(patientId?: string) {
  const { user, role, isAuthenticated } = useAuth();
  const userId = user?.id;
  return useQuery<AiChatConversation>({
    queryKey: ["chat", userId, "ai", patientId ?? "me"],
    enabled:
      isAuthenticated &&
      !!userId &&
      (role === ROLES.PATIENT || (role === ROLES.DOCTOR && !!patientId)),
    staleTime: Infinity,
    queryFn: async ({ signal }) => {
      if (role === ROLES.PATIENT) {
        return secureFetch("/chat/conversations/ai", {
          method: "POST",
          signal: signal,
        });
      } else if (role === ROLES.DOCTOR) {
        return secureFetch(`/chat/conversations/ai/patients/${patientId}`, {
          method: "POST",
          signal: signal,
        });
      }
      throw new Error("Invalid role for AI Chat");
    },
  });
}
