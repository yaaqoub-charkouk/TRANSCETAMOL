import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { secureFetch } from "../services/api";
import type {
  FamilySummary,
  VerificationSummary,
} from "../pages/admin/AdminDashboardTypes";
import {
  demoFamilySummary,
  demoVerificationSummary,
} from "../pages/admin/Review.mock";

export function useAdminDashboard() {
  const { user, role, isAuthenticated, isMockAuth } = useAuth();
  const enabled = isAuthenticated && role === "ADMIN";

  // Separate queries keep one section available if the other service is down.
  const family = useQuery<FamilySummary>({
    queryKey: ["admin-dashboard", user?.id, isMockAuth, "family"],
    queryFn: ({ signal }) =>
      isMockAuth
        ? Promise.resolve(demoFamilySummary())
        : secureFetch("/administration/family/admin/summary", { signal }),
    enabled,
    staleTime: 30_000,
  });
  const verification = useQuery<VerificationSummary>({
    queryKey: ["admin-dashboard", user?.id, isMockAuth, "verification"],
    queryFn: ({ signal }) =>
      isMockAuth
        ? Promise.resolve(demoVerificationSummary())
        : secureFetch("/doctor-verifications/admin/dashboard", { signal }),
    enabled,
    staleTime: 30_000,
  });

  return { family, verification };
}
