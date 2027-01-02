import { useInfiniteQuery, useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import { ROLES } from "../types";
import type {
  Activity,
  FamilySummary,
  VerificationSummary,
} from "../pages/admin/AdminDashboardTypes";

export function useAdminDashboard() {
  const { user, role, isAuthenticated } = useAuth();
  const enabled = isAuthenticated && role === ROLES.ADMIN && Boolean(user?.id);

  // Separate queries keep one section available if the other service is down.
  const family = useQuery<FamilySummary>({
    queryKey: ["admin-dashboard", user?.id, "family"],
    queryFn: ({ signal }) =>
      secureFetch("/administration/family/admin/summary", { signal }),
    enabled,
    staleTime: 30_000,
  });
  const verification = useQuery<VerificationSummary>({
    queryKey: ["admin-dashboard", user?.id, "verification"],
    queryFn: ({ signal }) =>
      secureFetch("/doctor-verifications/admin/dashboard", { signal }),
    enabled,
    staleTime: 30_000,
  });

  return { family, verification };
}

export function useAdminActivity(section: "family" | "verification") {
  const { user, role, isAuthenticated } = useAuth();
  const path =
    section === "family"
      ? "/administration/family/admin"
      : "/doctor-verifications/admin";

  return useInfiniteQuery({
    queryKey: ["admin-dashboard", user?.id, "activity", section],
    initialPageParam: 0,
    queryFn: ({
      pageParam,
      signal,
    }): Promise<{ content: Activity[]; last: boolean }> =>
      secureFetch(`${path}/activity?page=${pageParam}`, { signal }),
    getNextPageParam: (page, pages) => (page.last ? undefined : pages.length),
    enabled: isAuthenticated && role === ROLES.ADMIN && Boolean(user?.id),
  });
}
