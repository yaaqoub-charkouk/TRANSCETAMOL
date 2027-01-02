import Dashboard from "../../pages/Dashboard";
import { ROLES } from "../../types";
import { adminSidebarSections } from "./adminNav";

export default function AdminView() {
  return <Dashboard sections={adminSidebarSections} role={ROLES.ADMIN} />;
}
