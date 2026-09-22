import { useEffect } from "react";


import { Navigate } from "react-router";
import type { Role } from "../../types";
import { useAuth } from "../../context/AuthContext";
import { useCurrentUser } from "../../hooks/useUser";
import { Loader } from "lucide-react";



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

  if (requireProfileCompleted) {
    if (isLoading) {
      return <Loader />;
    }

    if (isError || (user && !user.profile_completed)) {
      return <Navigate to="/complete-profile" replace />;
    }
  }

  if (
    (allowedRole && role !== allowedRole) ||
    (allowedRoles && (!role || !allowedRoles.includes(role)))
  ) {
    if (role) {
      return <Navigate to={`/${role.toLowerCase()}/dashboard`} replace />;
    }
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}
