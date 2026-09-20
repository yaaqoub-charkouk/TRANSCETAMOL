import { useQuery } from "@tanstack/react-query";
import { secureFetch } from "../services/api";
import type { User } from "../types";

export function useCurrentUser(options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: ["currentUser"],
    queryFn: () => secureFetch("/user/users/me") as Promise<User>,
    enabled: options?.enabled,
  });
}
