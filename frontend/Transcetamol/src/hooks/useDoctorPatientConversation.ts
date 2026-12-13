import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type { DoctorChatConversation } from "../types/medical";

export function useDoctorPatientConversation() {
  const { user, isAuthenticated } = useAuth();
  const userId = user?.id;

  return useQuery<DoctorChatConversation[]>({
    queryKey: ["chat", userId],
    queryFn: ({ signal }) =>
      secureFetch("/chat/conversations/doctor-patient", { signal }),
    enabled: isAuthenticated && !!userId,
  });
}
