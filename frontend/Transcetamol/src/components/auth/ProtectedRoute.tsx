import { useEffect } from "react";

import { Navigate } from "react-router";
import { getRoleHomePath, type Role } from "../../types";
import { useAuth } from "../../context/AuthContext";
import { useCurrentUser } from "../../hooks/useUser";
import { Loader } from "lucide-react";
import Button from "../ui/Button";

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRole?: Role;
  allowedRoles?: Role[];
  requireProfileCompleted?: boolean;
}

export default function ProtectedRoute({
  children,
  allowedRole,
  allowedRoles,
  requireProfileCompleted = true,
}: ProtectedRouteProps) {
  const { isAuthenticated, isMockAuth, login, role } = useAuth();
  const {
    data: user,
    isLoading,
    isError,
    isFetching,
    refetch,
  } = useCurrentUser({
    enabled: isAuthenticated && requireProfileCompleted && !isMockAuth,
  });

  useEffect(() => {
    if (!isAuthenticated) {
      login();
    }
  }, [isAuthenticated, login]);

  if (!isAuthenticated) {
    return null;
  }

  if (requireProfileCompleted && !isMockAuth) {
    if (isLoading) {
      return (
        <div role="status" className="flex justify-center p-6">
          <Loader className="animate-spin" aria-hidden="true" />
          <span className="sr-only">Loading user profile...</span>
        </div>
      );
    }

    if (isError || !user) {
      return (
        <div className="flex flex-col items-center gap-4 p-6">
          <p role="alert">
            Couldn't load your profile. Please try again later.
          </p>
          <Button
            type="button"
            disabled={isFetching}
            onClick={() => refetch()}
            className="disabled:opacity-50"
            aria-label="Retry loading user profile"
          >
            {isFetching ? "Loading..." : "Retry"}
          </Button>
        </div>
      );
    }
    if (!user.profileCompleted)
      return <Navigate to="/complete-profile" replace />;
  }

  if (
    (allowedRole && role !== allowedRole) ||
    (allowedRoles && (!role || !allowedRoles.includes(role)))
  ) {
    if (role) {
      return <Navigate to={getRoleHomePath(role)} replace />;
    }
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}
