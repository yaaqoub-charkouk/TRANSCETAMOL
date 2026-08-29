import { useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import type { Role } from "../types";
import { Navigate } from "react-router";

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRole: Role;
}
export default function ProtectedRoute({
  children,
  allowedRole,
}: ProtectedRouteProps) {
  const { isAuthenticated, login, role } = useAuth();

  useEffect(() => {
    if (!isAuthenticated) {
      login();
    }
  }, [isAuthenticated, login]);
  if (!isAuthenticated) {
    return null;
  }
  if (allowedRole && role !== allowedRole) {
    if (role) {
      return <Navigate to={`/${role.toLowerCase()}/dashboard`} replace />;
    }
    return <Navigate to="/" replace />;
  }
  return <>{children}</>;
}
