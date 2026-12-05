import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { ApiError, secureFetch } from "../services/api";
import type {
  FriendResponse,
  DoctorPublicResponse,
  MyDoctorsResponse,
} from "../types/medical";

export function useMyDoctors(status: MyDoctorsResponse["status"]) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  return useQuery<MyDoctorsResponse[]>({
    queryKey: ["my-doctors", user?.id, status],
    queryFn: ({ signal }) =>
      secureFetch(`/user/patients/me/doctors?status=${status}`, { signal }),
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
  });
}

export function useDoctorProfile(doctorId: string | undefined) {
  return useQuery<DoctorPublicResponse>({
    queryKey: ["doctor-profile", doctorId],
    queryFn: async ({ signal }) => {
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/user/doctors/${doctorId}/public`,
        { signal },
      );
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
    enabled: !!doctorId,
  });
}

export function useMyFriends(status: FriendResponse["friendshipStatus"]) {
  const { user, isAuthenticated, isMockAuth } = useAuth();

  return useQuery<FriendResponse[]>({
    queryKey: ["my-friends", user?.id, status],
    queryFn: ({ signal }) =>
      secureFetch(`/user/patients/me/friends?status=${status}`, { signal }),
    enabled: isAuthenticated && !isMockAuth && !!user?.id,
    refetchOnWindowFocus: "always",
  });
}

const presenceBatchSize = 100;

type FriendPresence = { userId: string; online: boolean };

export function useFriendPresence(friendIds: string[]) {
  const { user, isAuthenticated, isMockAuth } = useAuth();
  const ids = [...new Set(friendIds)].sort();

  return useQuery({
    queryKey: ["friend-presence", user?.id, ids],
    enabled: isAuthenticated && !isMockAuth && !!user?.id && ids.length > 0,
    refetchInterval: 30_000,
    queryFn: async ({ signal }) => {
      const presence = new Map<string, boolean>();
      for (let start = 0; start < ids.length; start += presenceBatchSize) {
        const params = new URLSearchParams();
        for (const id of ids.slice(start, start + presenceBatchSize)) {
          params.append("userIds", id);
        }
        const batch: FriendPresence[] = await secureFetch(
          `/chat/presence?${params}`,
          { signal },
        );
        for (const friend of batch) {
          presence.set(friend.userId, friend.online);
        }
      }
      return presence;
    },
  });
}

type UpdateFriendInput = {
  doctorUserId: string;
  action: "send" | "cancel" | "remove";
};

export function useUpdateFriend() {
  const { user } = useAuth();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ doctorUserId, action }: UpdateFriendInput) =>
      secureFetch(`/user/patients/me/friends/${doctorUserId}`, {
        method: action === "send" ? "POST" : "DELETE",
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ["my-friends", user?.id] }),
  });
}
