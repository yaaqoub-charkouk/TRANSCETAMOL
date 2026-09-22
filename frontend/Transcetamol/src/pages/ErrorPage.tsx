import NavBar from "../components/navigation/NavBar";
import PublicNavbar from "../components/navigation/PublicNavbar";
import Button from "../components/ui/Button";
import { useAuth } from "../context/AuthContext";
import { doctorSidebarSections } from "../features/doctor/doctorNav";
import { patientSidebarSections } from "../features/patient/PatientNav";
import { ROLES } from "../types";
import type { NavSection } from "../types/nav";
import { Link } from "react-router";

export default function ErrorPage() {
  const { isAuthenticated, role } = useAuth();
  const section: NavSection[] | undefined =
    role === ROLES.PATIENT
      ? patientSidebarSections
      : role === ROLES.DOCTOR
        ? doctorSidebarSections
        : undefined;
  //   : role === ROLES.SECRETARY ? secretarySidebarSections : adminSidebarSection; //TODO: uncomment when the admin and secretary are implemented
  return (
    <>
      {isAuthenticated ? (
        <NavBar role={role} sections={section} />
      ) : (
        <PublicNavbar />
      )}
      <div className="flex flex-col items-center justify-center min-h-screen bg-canvas">
        <h1 className="text-4xl text-red-500 text-bold">Something went wrong</h1>
        <Button variant="primary" size="md" >
          <Link to="/">Go Home</Link>
        </Button>

      </div>
    </>
  );
}
