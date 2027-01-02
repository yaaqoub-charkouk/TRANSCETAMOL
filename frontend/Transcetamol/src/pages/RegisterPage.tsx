import RegisterForm from "../components/auth/RegisterForm";
import AuthRoleProvider from "../context/AuthRoleProvider";
import AuthLayout from "../features/auth/AuthLayout";
import { useAuth } from "../context/AuthContext";
import { Navigate } from "react-router";
import { getRoleHomePath } from "../types";

export default function RegisterPage() {
  const { isAuthenticated, role } = useAuth();

  if (isAuthenticated && role) {
    return <Navigate to={getRoleHomePath(role)} replace />;
  }

  return (
    <AuthRoleProvider>
      <AuthLayout>
        <RegisterForm />
      </AuthLayout>
    </AuthRoleProvider>
  );
}
