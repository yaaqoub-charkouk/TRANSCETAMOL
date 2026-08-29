import { doctorSidebarSections } from "./doctorNav";
import Dashboard from "../../pages/Dashboard";
import { ROLES } from "../../types/index";

export default function DoctorView() {
  const sections = doctorSidebarSections;
  return (
    <>
      <Dashboard sections={sections} role={ROLES.DOCTOR} />
    </>
  );
}
