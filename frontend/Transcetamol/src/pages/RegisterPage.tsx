import RegisterForm from "../components/auth/RegisterForm";
import AuthRoleProvider from "../context/AuthRoleProvider";
import AuthLayout from "../features/auth/AuthLayout";
import { useAuth } from "../context/AuthContext";
import { Navigate } from "react-router";

export default function RegisterPage() {
  const { isAuthenticated, role } = useAuth();

  if (isAuthenticated && role) {
    return <Navigate to={`/${role.toLowerCase()}/dashboard`} replace />;
  }

  return (
    <AuthRoleProvider>
      <AuthLayout>
        <RegisterForm />
      </AuthLayout>
    </AuthRoleProvider>
  );
}
