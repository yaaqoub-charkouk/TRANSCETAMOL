import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type { DoctorChatListResponse } from "../types/medical";

export function useDoctorPatientConversation() {
  const { user, isAuthenticated } = useAuth();
  const userId = user?.id;

  return useQuery<DoctorChatListResponse>({
    queryKey: ["chat", userId],
    queryFn: ({ signal }) =>
      secureFetch("/chat/conversations/doctor-patient", { signal }),
    enabled: isAuthenticated && !!userId,
  });
}
