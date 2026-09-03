import { Loader } from "lucide-react";
import { useAuth } from "../context/AuthContext";

export default function ProfileCompletionLayout() {
  const { role, user, isLoading } = useAuth();
  if (isLoading) return <Loader />;
  const activeRole = role?.toUpperCase() || "PATIENT";
  if (!user) return <Loader />;
  return (
    <>
      <header>
        <div>
          <h2>Complete Your {activeRole} Profile</h2>
        </div>
      </header>
    </>
  );
}
