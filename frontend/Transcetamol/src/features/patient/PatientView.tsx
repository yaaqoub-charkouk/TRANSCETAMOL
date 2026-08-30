import { patientSidebarSections } from "./PatientNav";
import Dashboard from "../../pages/Dashboard";
import { ROLES } from "../../types/index";

export default function PatientView() {
  const sections = patientSidebarSections;
  return (
    <>
      <Dashboard sections={sections} role={ROLES.PATIENT} />
    </>
  );
}
