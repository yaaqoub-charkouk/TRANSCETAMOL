import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type { ChatContactResponse, FriendResponse } from "../types/medical";

export function useChatContacts(enabled: boolean) {
  const { user, role, isAuthenticated, isMockAuth } = useAuth();
  const userId = user?.id;

  return useQuery<ChatContactResponse[]>({
    queryKey: ["chat-contacts", userId, role],
    enabled:
      enabled &&
      isAuthenticated &&
      !isMockAuth &&
      !!userId &&
      (role === "PATIENT" || role === "DOCTOR"),
    queryFn: async ({ signal }) => {
      if (role === "PATIENT") {
        return secureFetch("/user/patients/me/chat-contacts", { signal });
      }
      const friends: FriendResponse[] = await secureFetch(
        "/user/doctors/me/friends?status=ACCEPTED",
        { signal },
      );
      return friends.map((friend) => ({
        userId: friend.userId,
        firstName: friend.firstName,
        lastName: friend.lastName,
        profilePictureId: friend.profilePictureId,
        relationship: "FRIEND",
      }));
    },
  });
}
