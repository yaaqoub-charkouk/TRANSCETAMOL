import NavBar from "../components/navigation/NavBar";
import PublicNavbar from "../components/navigation/PublicNavbar";
import { useAuth } from "../context/AuthContext";
import { doctorSidebarSections } from "../features/doctor/doctorNav";
import { patientSidebarSections } from "../features/patient/PatientNav";
import { ROLES } from "../types";
import type { NavSection } from "../types/nav";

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
    </>
  );
}
