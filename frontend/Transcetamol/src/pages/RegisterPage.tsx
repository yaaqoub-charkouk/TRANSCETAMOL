import RegisterForm from "../components/ui/RegisterForm";
import { AuthProvider } from "../context/AuthProvider";
import AuthRoleProvider from "../context/AuthRoleProvider";
import AuthLayout from "../features/auth/AuthLayout";

export default function RegisterPage() {
  return (
    <AuthProvider>
      <AuthRoleProvider>
        <AuthLayout>
          <RegisterForm />
        </AuthLayout>
      </AuthRoleProvider>
    </AuthProvider>
  );
}
