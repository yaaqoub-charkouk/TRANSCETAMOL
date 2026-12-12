import { Outlet } from "react-router";
import PublicNavbar from "../components/navigation/PublicNavbar";
import { useAuth } from "../context/AuthContext";
import PatientView from "../features/patient/PatientView";
import { ROLES } from "../types";

export default function DoctorProfileLayout() {
  const { isAuthenticated, role } = useAuth();

  if (isAuthenticated && role === ROLES.PATIENT) {
    return <PatientView />;
  }

  return (
    <>
      <PublicNavbar />
      <main>
        <Outlet />
      </main>
    </>
  );
}
